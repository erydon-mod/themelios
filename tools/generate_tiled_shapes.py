#!/usr/bin/env python3
"""Generate Themelios Tiled shapes from local geometry and the shared stone tile banks."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

from sync_languages import LANGUAGES, PREFIX, localized_name, read


ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets"
BASIC_SHAPES = ("block", "slab", "stairs", "layer", "layer_vertical", "slice_horizontal", "slice_vertical", "post")
SHAPES = BASIC_SHAPES + ("cornice_small", "cornice_large", "cylinder_small", "cylinder_large")
DARK_GROUT = {"calacattum", "glacium", "latmion", "mielonyx", "rosinium", "striatus"}
SHARED_GROUT = Path("minecraft/textures/optifine/ctm/tiled_grout")
STAGGERED_PHASES = (*range(0, 36, 2), *range(1, 36, 2))


def json_bytes(value, indent=2):
    return (json.dumps(value, ensure_ascii=False, indent=indent) + "\n").encode("utf-8")


def clone_basic_shape(outputs, material, stock, shape):
    """Keep Themelios's model closure separate from ERYDON's installed resources."""
    bank = f"minecraft:optifine/ctm/{stock}/0"
    cloned = {}

    def clone_model(model_id):
        namespace, path = model_id.split(":", 1) if ":" in model_id else ("minecraft", model_id)
        if namespace == "minecraft" or not path.rsplit("/", 1)[-1].startswith(material + "_"):
            return model_id
        if model_id in cloned:
            return cloned[model_id]
        target = f"themelios:block/tiled/{stock}/{namespace}/{path}"
        cloned[model_id] = target
        model = read(ASSETS / namespace / "models" / (path + ".json"))
        if "parent" in model:
            model["parent"] = clone_model(model["parent"])
        for key, value in model.get("textures", {}).items():
            if not value.startswith("#"):
                model["textures"][key] = bank
        outputs[ASSETS / "themelios/models/block/tiled" / stock / namespace / (path + ".json")] = json_bytes(model)
        return target

    def rewrite(value):
        if isinstance(value, dict):
            return {key: clone_model(item) if key in ("model", "parent") else rewrite(item)
                    for key, item in value.items()}
        if isinstance(value, list):
            return [rewrite(item) for item in value]
        return value

    source_id = f"{stock}_{shape}"
    tiled_id = f"{stock}_tiled_{shape}"
    for folder in ("themelios/blockstates", "themelios/models/item"):
        document = rewrite(read(ASSETS / folder / (source_id + ".json")))
        outputs[ASSETS / folder / (tiled_id + ".json")] = json_bytes(document)


def resources():
    terms = read(ROOT / "config/language-terms.json")
    languages = {language: read(ASSETS / "themelios/lang" / (language + ".json")) for language in LANGUAGES}
    outputs = {}
    for material in terms["materials"]:
        for aged in (False, True):
            stock = f"{material}_aged" if aged else material
            tiled = f"{stock}_tiled"
            stock_bank = f"optifine/ctm/{stock}"
            block_ids = []
            for shape in SHAPES:
                base_id = f"{stock}_{shape}"
                tiled_id = f"{tiled}_{shape}"
                block_ids.append(tiled_id)
                if shape in BASIC_SHAPES:
                    clone_basic_shape(outputs, material, stock, shape)
                else:
                    parent = read(ASSETS / "themelios/models/item" / (base_id + ".json"))["parent"]
                    namespace, model_path = parent.split(":", 1)
                    component = ASSETS / namespace / "models" / (model_path + ".json")
                    tiled_parent = parent.rsplit("/", 1)[0] + "/" + tiled_id
                    for folder in ("themelios/blockstates", "themelios/models/item"):
                        source = ASSETS / folder / (base_id + ".json")
                        target = ASSETS / folder / (tiled_id + ".json")
                        outputs[target] = source.read_bytes().replace(parent.encode(), tiled_parent.encode())
                    source_model = read(component)
                    source_model["textures"] = {
                        key: f"minecraft:{stock_bank}/0" for key in source_model["textures"]
                    }
                    outputs[component.with_name(tiled_id + ".json")] = json_bytes(source_model)

                key = PREFIX + tiled_id
                display = languages["en_us"][PREFIX + base_id]
                label = f"{terms['materials'][material]}{' Aged' if aged else ''}"
                languages["en_us"][key] = display.replace(label, label + " Tiled", 1)
                for language in LANGUAGES[1:]:
                    languages[language][key] = localized_name(tiled_id, language, terms)

            finish = "aged" if aged else "polished"
            tone = "dark" if material in DARK_GROUT else "light"
            tiles = " ".join(f"textures/{stock_bank}/{phase}" for phase in STAGGERED_PHASES)
            matches = " ".join("themelios:" + name for name in block_ids)
            rule = ASSETS / "minecraft/optifine/ctm/themelios" / tiled / f"a_{tiled}_base.properties"
            outputs[rule] = (
                "method=repeat\nwidth=6\nheight=6\nsynapheiaRepeatSelection=staggered_random\n"
                f"synapheiaGrout={finish}_{tone}\ntiles={tiles}\nmatchBlocks={matches}\n"
                f"matchTiles={stock_bank}/0\nfaces=all\nconnect=block\ninnerSeams=true\npriority=10\n"
            ).encode("ascii")
    search = {
        "en_us": "tiled|tile|tiles|grout|joints",
        "de_de": "gefliest|fliese|fliesen|fuge|fugen",
        "es_es": "embaldosado|baldosa|baldosas|junta|pavimento",
        "fr_fr": "carrelé|carreau|carreaux|carrelage|joints",
        "ja_jp": "タイル張り|タイル|目地",
    }
    for language, values in languages.items():
        values["search.themelios.tiled"] = search[language]
        values["tag.item.themelios.tiled"] = terms["tag_groups"]["tiled"][language]
        path = ASSETS / "themelios/lang" / (language + ".json")
        outputs[path] = json_bytes(values, 4 if language == "en_us" else 2)
    return outputs


def shared_grout(erydon_source):
    if erydon_source is not None:
        source = erydon_source.resolve() / "src/main/resources"
        if read(source / "fabric.mod.json")["id"] != "erydon":
            raise ValueError(f"Not the authoritative ERYDON source: {erydon_source}")
        source = source / "assets"
    else:
        source = ASSETS
    paths = [
        SHARED_GROUT / str(size) / f"{finish}_{tone}{suffix}.png"
        for size in (16, 32, 64)
        for finish in ("aged", "polished")
        for tone in ("dark", "light")
        for suffix in ("", "_n", "_s")
    ]
    return {ASSETS / path: (source / path).read_bytes() for path in paths}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--erydon-source", type=Path, help="Verify or refresh the shared grout from the live ERYDON source.")
    args = parser.parse_args()
    outputs = resources() | shared_grout(args.erydon_source)
    changed = [path for path, data in outputs.items() if not path.is_file() or path.read_bytes() != data]
    if args.check and changed:
        parser.exit(1, f"{len(changed)} stale Themelios Tiled resources; first: {changed[0].relative_to(ROOT)}\n")
    for path in changed:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(outputs[path])
    print(f"Themelios Tiled: {len(outputs)} generated resources, {len(changed)} updated")


if __name__ == "__main__":
    main()
