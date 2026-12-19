load("//rule:libraries.bzl", "fabric_jij_deps", _library = "library")

_libraries = [
    _library("androidx.compose.runtime:runtime-saveable-desktop:1.10.3"),
    _library("androidx.savedstate:savedstate-desktop:1.3.3"),
    _library("androidx.savedstate:savedstate-compose-desktop:1.3.3"),
    _library("androidx.lifecycle:lifecycle-common-jvm:2.9.4"),
    _library("androidx.lifecycle:lifecycle-runtime-desktop:2.9.4", "androidx.lifecycle:lifecycle-common-jvm:2.9.4"),
    _library("androidx.lifecycle:lifecycle-runtime-compose-desktop:2.9.4"),
    _library("androidx.arch.core:core-common:2.2.0"),
    _library("com.arkivanov.decompose:decompose-jvm:3.5.0"),
    _library("com.arkivanov.essenty:lifecycle-jvm:2.5.0"),
    _library("com.arkivanov.essenty:instance-keeper-jvm:2.5.0"),
    _library("com.arkivanov.essenty:state-keeper-jvm:2.5.0"),
    _library("com.arkivanov.essenty:back-handler-jvm:2.5.0"),
    _library("com.arkivanov.essenty:utils-internal-jvm:2.5.0"),
    _library("com.arkivanov.essenty:lifecycle-coroutines-jvm:2.5.0"),
    _library("com.ubertob.kondor:kondor-core:4.1.0"),
    _library("com.ubertob.kondor:kondor-outcome:4.1.0"),
]

touchcontroller_libraries = [lib.label for lib in _libraries]
touchcontroller_library_coordinates = [lib.coordinate for lib in _libraries]
touchcontroller_fabric_libraries = {lib.label: (lib.name + ":" + lib.version) for lib in _libraries}
touchcontroller_forge_libraries = {lib.label: (lib.coordinate + ":LIBRARY") for lib in _libraries}
touchcontroller_neoforge_libraries = {lib.label: (lib.coordinate + ":LIBRARY") for lib in _libraries}
touchcontroller_merge_deps = {lib.name: lib.merge_dep for lib in _libraries if lib.merge_dep}
touchcontroller_unified_deps = {lib.name: lib.label for lib in _libraries}
touchcontroller_unified_forge = {lib.name: lib.constraints for lib in _libraries}
touchcontroller_unified_neoforge = {lib.name: lib.constraints for lib in _libraries}
touchcontroller_unified_fabric = {lib.name: lib.version for lib in _libraries}

# Combine supports more game version than TouchController; Once they are matches, these declaration can be removed

combine_common_deps = {
    "combine-common": "//combine/backend/minecraft:minecraft_common_standalone",
    "combine-26-1": "//combine/backend/minecraft/versions/26.1:26.1_merged",
    "combine-26-2": "//combine/backend/minecraft/versions/26.2:26.2_merged",
    "combine-26-3": "//combine/backend/minecraft/versions/26.3:26.3_merged",
    "combine-26-4": "//combine/backend/minecraft/versions/26.4:26.4_merged",
}

combine_fabric_deps = {
    "combine-fabric-1-20-1": "//combine/backend/minecraft/fabric/1.20.1",
    "combine-fabric-1-21-1": "//combine/backend/minecraft/fabric/1.21.1",
    "combine-fabric-1-21-10": "//combine/backend/minecraft/fabric/1.21.10",
    "combine-fabric-1-21-11": "//combine/backend/minecraft/fabric/1.21.11",
}

combine_forge_deps = {
    "combine-forge-1-20-1": "//combine/backend/minecraft/forge/1.20.1",
}

combine_neoforge_deps = {
    "combine-neoforge-1-21-1": "//combine/backend/minecraft/neoforge/1.21.1",
    "combine-neoforge-1-21-10": "//combine/backend/minecraft/neoforge/1.21.10",
    "combine-neoforge-1-21-11": "//combine/backend/minecraft/neoforge/1.21.11",
}

combine_fabric_config = {
    "combine-common": "=",
    "combine-fabric-1-20-1": "=",
    "combine-fabric-1-21-1": "=",
    "combine-fabric-1-21-10": "=",
    "combine-fabric-1-21-11": "=",
    "combine-26-1": "=",
    "combine-26-2": "=",
    "combine-26-3": "=",
    "combine-26-4": "=",
}

combine_forge_config = {
    "combine-common": "",
    "combine-forge-1-20-1": "minecraft: +[1.20.1]",
}

combine_neoforge_config = {
    "combine-common": "",
    "combine-neoforge-1-21-1": "minecraft: +[1.21.1]",
    "combine-neoforge-1-21-10": "minecraft: +[1.21.10]",
    "combine-neoforge-1-21-11": "minecraft: +[1.21.11]",
    "combine-26-1": "minecraft: +[26.1,26.2)",
    "combine-26-2": "minecraft: +[26.2]",
    "combine-26-3": "minecraft: +[26.3]",
    "combine-26-4": "minecraft: +[26.4]",
}

touchcontroller_common_deps = combine_common_deps | {
    "combine-theme-blackstone": "//combine/theme/blackstone:blackstone_common",
    "combine-theme-blackstone-atlas": "//combine/theme/blackstone:blackstone_atlas",
    "combine-theme-blackstone-vanilla": "//combine/theme/blackstone:blackstone_vanilla",
    "touchcontroller-api": "//touchcontroller/api",
    "touchcontroller-common": "//touchcontroller/common:common_merged",
    "touchcontroller-lang-modern": "//touchcontroller/resources/lang:lang",
    "touchcontroller-texture": "//touchcontroller/resources/texture:texture_common",
    "touchcontroller-texture-atlas": "//touchcontroller/resources/texture:texture_atlas",
    "touchcontroller-texture-vanilla": "//touchcontroller/resources/texture:texture_vanilla",
    "touchcontroller-26-1": "//touchcontroller/versions/26.1:26.1_merged",
    "touchcontroller-26-2": "//touchcontroller/versions/26.2:26.2_merged",
    "touchcontroller-26-3": "//touchcontroller/versions/26.3:26.3_merged",
    "touchcontroller-26-4": "//touchcontroller/versions/26.4:26.4_merged",
}

touchcontroller_forge_deps = combine_forge_deps | {
    "touchcontroller-1-20-1-forge": "//touchcontroller/versions/forge/1.20.1",
}

touchcontroller_neoforge_deps = combine_neoforge_deps | {
    "touchcontroller-1-21-1-neoforge": "//touchcontroller/versions/neoforge/1.21.1",
    "touchcontroller-1-21-10-neoforge": "//touchcontroller/versions/neoforge/1.21.10",
    "touchcontroller-1-21-11-neoforge": "//touchcontroller/versions/neoforge/1.21.11",
    "touchcontroller-26-1-neoforge": "//touchcontroller/versions/neoforge/26.1",
    "touchcontroller-26-1-2-neoforge": "//touchcontroller/versions/neoforge/26.1.2",
    "touchcontroller-26-2-neoforge": "//touchcontroller/versions/neoforge/26.2",
    "touchcontroller-26-3-neoforge": "//touchcontroller/versions/neoforge/26.3",
    "touchcontroller-26-4-neoforge": "//touchcontroller/versions/neoforge/26.4",
}

touchcontroller_forge_config = combine_forge_config | {
    "combine-theme-blackstone": "",
    "combine-theme-blackstone-atlas": "minecraft: +(,1.21.1]",
    "touchcontroller-api": "",
    "touchcontroller-common": "",
    "touchcontroller-lang-modern": "minecraft: +[1.13,)",
    "touchcontroller-texture": "",
    "touchcontroller-texture-atlas": "minecraft: +[1.20.1]",
    "touchcontroller-1-20-1-forge": "minecraft: +[1.20.1]",
}

touchcontroller_neoforge_config = combine_neoforge_config | {
    "combine-theme-blackstone": "",
    "combine-theme-blackstone-atlas": "minecraft: +(,1.21.1]",
    "combine-theme-blackstone-vanilla": "minecraft: +(1.21.1,)",
    "touchcontroller-api": "",
    "touchcontroller-common": "",
    "touchcontroller-lang-modern": "minecraft: +[1.13,)",
    "touchcontroller-texture": "",
    "touchcontroller-texture-atlas": "minecraft: +[1.21.1]",
    "touchcontroller-texture-vanilla": "minecraft: +[1.21.10,26.4]",
    "touchcontroller-1-21-1-neoforge": "minecraft: +[1.21.1]",
    "touchcontroller-1-21-10-neoforge": "minecraft: +[1.21.10]",
    "touchcontroller-1-21-11-neoforge": "minecraft: +[1.21.11]",
    "touchcontroller-26-1": "minecraft: +[26.1,26.2)",
    "touchcontroller-26-1-neoforge": "minecraft: +[26.1,26.1.2)",
    "touchcontroller-26-1-2-neoforge": "minecraft: +[26.1.2]",
    "touchcontroller-26-2": "minecraft: +[26.2]",
    "touchcontroller-26-2-neoforge": "minecraft: +[26.2]",
    "touchcontroller-26-3": "minecraft: +[26.3]",
    "touchcontroller-26-3-neoforge": "minecraft: +[26.3]",
    "touchcontroller-26-4": "minecraft: +[26.4]",
    "touchcontroller-26-4-neoforge": "minecraft: +[26.4]",
}

touchcontroller_fabric_deps = combine_fabric_deps | {
    "touchcontroller-1-20-1-fabric": "//touchcontroller/versions/fabric/1.20.1",
    "touchcontroller-1-21-1-fabric": "//touchcontroller/versions/fabric/1.21.1",
    "touchcontroller-1-21-10-fabric": "//touchcontroller/versions/fabric/1.21.10",
    "touchcontroller-1-21-11-fabric": "//touchcontroller/versions/fabric/1.21.11",
    "touchcontroller-26-1-fabric": "//touchcontroller/versions/fabric/26.1",
    "touchcontroller-26-2-fabric": "//touchcontroller/versions/fabric/26.2",
    "touchcontroller-26-3-fabric": "//touchcontroller/versions/fabric/26.3",
    "touchcontroller-26-4-fabric": "//touchcontroller/versions/fabric/26.4",
}

touchcontroller_fabric_config = combine_fabric_config | {
    "combine-theme-blackstone": "=",
    "combine-theme-blackstone-atlas": "=",
    "combine-theme-blackstone-vanilla": "=",
    "touchcontroller-common": "=",
    "touchcontroller-api": "=",
    "touchcontroller-lang-modern": "=",
    "touchcontroller-texture": "=",
    "touchcontroller-texture-atlas": "=",
    "touchcontroller-texture-vanilla": "=",
    "touchcontroller-1-20-1-fabric": "=",
    "touchcontroller-1-21-1-fabric": "=",
    "touchcontroller-1-21-10-fabric": "=",
    "touchcontroller-1-21-11-fabric": "=",
    "touchcontroller-26-1": "=",
    "touchcontroller-26-1-fabric": "=",
    "touchcontroller-26-2": "=",
    "touchcontroller-26-2-fabric": "=",
    "touchcontroller-26-3": "=",
    "touchcontroller-26-3-fabric": "=",
    "touchcontroller-26-4": "=",
    "touchcontroller-26-4-fabric": "=",
}

touchcontroller_fabric_jij_deps = fabric_jij_deps(
    touchcontroller_common_deps | touchcontroller_fabric_deps,
    renames = {
        "combine-fabric-1-20-1": "combine-1-20-1",
        "combine-fabric-1-21-1": "combine-1-21-1",
        "combine-fabric-1-21-10": "combine-1-21-10",
        "combine-fabric-1-21-11": "combine-1-21-11",
        "touchcontroller-1-20-1-fabric": "touchcontroller-1-20-1",
        "touchcontroller-1-21-1-fabric": "touchcontroller-1-21-1",
        "touchcontroller-1-21-10-fabric": "touchcontroller-1-21-10",
        "touchcontroller-1-21-11-fabric": "touchcontroller-1-21-11",
    },
    excludes = ["combine-common"],
) | {
    "//combine/backend/minecraft/fabric:fabric_unmerged": "combine:=",
}

touchcontroller_deps_versions = {
    "combine-26-1": ["26.1", "26.1.1", "26.1.2"],
    "combine-26-2": ["26.2"],
    "combine-26-3": ["26.3"],
    "combine-26-4": ["26.4"],
    "combine-fabric-1-20-1": ["1.20.1"],
    "combine-fabric-1-21-1": ["1.21.1"],
    "combine-fabric-1-21-10": ["1.21.10"],
    "combine-fabric-1-21-11": ["1.21.11"],
    "combine-forge-1-20-1": ["1.20.1"],
    "combine-neoforge-1-21-1": ["1.21.1"],
    "combine-neoforge-1-21-10": ["1.21.10"],
    "combine-neoforge-1-21-11": ["1.21.11"],
    "touchcontroller-1-20-1-fabric": ["1.20.1"],
    "touchcontroller-1-20-1-forge": ["1.20.1"],
    "touchcontroller-1-21-1-fabric": ["1.21.1"],
    "touchcontroller-1-21-1-neoforge": ["1.21.1"],
    "touchcontroller-1-21-10-fabric": ["1.21.10"],
    "touchcontroller-1-21-10-neoforge": ["1.21.10"],
    "touchcontroller-1-21-11-fabric": ["1.21.11"],
    "touchcontroller-1-21-11-neoforge": ["1.21.11"],
    "touchcontroller-26-1": ["26.1", "26.1.1", "26.1.2"],
    "touchcontroller-26-1-2-neoforge": ["26.1.2"],
    "touchcontroller-26-1-fabric": ["26.1", "26.1.1", "26.1.2"],
    "touchcontroller-26-1-neoforge": ["26.1", "26.1.1"],
    "touchcontroller-26-2": ["26.2"],
    "touchcontroller-26-2-fabric": ["26.2"],
    "touchcontroller-26-2-neoforge": ["26.2"],
    "touchcontroller-26-3": ["26.3"],
    "touchcontroller-26-3-fabric": ["26.3"],
    "touchcontroller-26-3-neoforge": ["26.3"],
    "touchcontroller-26-4": ["26.4"],
    "touchcontroller-26-4-fabric": ["26.4"],
    "touchcontroller-26-4-neoforge": ["26.4"],
}

touchcontroller_fabric_deps_versions = {
    label: touchcontroller_deps_versions[key]
    for key, label in (touchcontroller_common_deps | touchcontroller_fabric_deps).items()
    if key in touchcontroller_deps_versions
}
