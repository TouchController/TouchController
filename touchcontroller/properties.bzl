"Common properties in TouchController"
touchcontroller_version = "0.3.1-alpha17"
touchcontroller_state = "alpha"
touchcontroller_description = "Bring controlling style of bedrock version to Java version!"
touchcontroller_license = "LGPL-3.0-or-later"
touchcontroller_license_link = "https://www.gnu.org/licenses/lgpl-3.0.html"
touchcontroller_homepage = "https://github.com/TouchController/TouchController"
touchcontroller_source = "https://github.com/TouchController/TouchController"
touchcontroller_issue_tracker = "https://github.com/TouchController/TouchController/issues"
touchcontroller_authors = ["fifth_light", "bukeyu"]
touchcontroller_texture_authors = ["fengzhou0w0", "APX201"]
touchcontroller_language_authors = [
    "fifth_light",
    "white_elephant",
    "StarmanMine142",
    "Xaerfly",
    "LanYun2022",
]
touchcontroller_contributors = [
    "fengzhou0w0",
    "white_elephant",
    "APX201",
    "Handsoneprin",
    "StarmanMine142",
    "Xaerfly",
    "LanYun2022",
    "Lessebq",
]

touchcontroller_forge_game_versions = [
    "1.20.1",
]

touchcontroller_neoforge_game_versions = [
    "1.21.1",
    "1.21.10",
    "1.21.11",
    "26.1",
    "26.1.1",
    "26.1.2",
    "26.2",
    "26.3",
    "26.4",
]
touchcontroller_fabric_game_versions = [
    "1.20.1",
    "1.21.1",
    "1.21.10",
    "1.21.11",
    "26.1",
    "26.1.1",
    "26.1.2",
    "26.2",
    "26.3",
    "26.4",
    "26.4.1",
]

def _transform_fabric_version(version):
    prefixs = {
        "snapshot": "alpha",
        "pre": "pre",
        "rc": "rc",
    }
    for (prefix, replacement) in prefixs.items():
        version = version.replace("-%s-" % prefix, "-%s." % replacement)
    return version

touchcontroller_fabric_mod_json_versions = [_transform_fabric_version(version) for version in touchcontroller_fabric_game_versions]

def _curseforge_game_version(version):
    dashed = version.replace(".", "-")
    parts = dashed.split("-")
    prefixs = ["snapshot", "pre", "rc"]
    for prefix in prefixs:
        if prefix in parts:
            year = parts[0]
            version_parts = parts[:parts.index(prefix)]
            return "minecraft-" + year + "-snapshots:" + "-".join(version_parts) + "-snapshot"
    return "minecraft-%s-%s:%s" % (parts[0], parts[1], dashed)

touchcontroller_fabric_curseforge_game_versions = [_curseforge_game_version(version) for version in touchcontroller_fabric_game_versions]
touchcontroller_neoforge_curseforge_game_versions = [_curseforge_game_version(version) for version in touchcontroller_neoforge_game_versions]
touchcontroller_forge_curseforge_game_versions = [_curseforge_game_version(version) for version in touchcontroller_forge_game_versions]

touchcontroller_api_version = "1.1.0"
touchcontroller_api_license = "Apache-2.0"
touchcontroller_api_description = "API for TouchController mod."
