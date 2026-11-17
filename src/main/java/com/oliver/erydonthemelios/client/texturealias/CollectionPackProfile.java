package com.oliver.erydonthemelios.client.texturealias;

/** Cached raw marker status; querying it never loads aliased textures. */
public interface CollectionPackProfile {
    CollectionResourcePackCompatibility.Report erydon$collectionStatus();
}
