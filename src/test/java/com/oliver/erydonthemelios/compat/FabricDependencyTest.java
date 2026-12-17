package com.oliver.erydonthemelios.compat;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class FabricDependencyTest {
    @Test
    void requiresRegistryAliasesBeforeStartingTheMod() throws Exception {
        var source = Files.readString(Path.of("src/main/resources/fabric.mod.json"));
        var dependencies = JsonParser.parseString(source).getAsJsonObject().getAsJsonObject("depends");
        assertTrue(dependencies.has("fabric-api"));
        var requirement = VersionPredicate.parse(dependencies.get("fabric-api").getAsString());
        assertFalse(requirement.test(Version.parse("0.116.1+1.21.1")));
        assertTrue(requirement.test(Version.parse("0.116.2+1.21.1")));

        var build = new Properties();
        try (var input = Files.newInputStream(Path.of("gradle.properties"))) {
            build.load(input);
        }
        assertTrue(requirement.test(Version.parse(build.getProperty("fabric_api_version"))));
    }
}
