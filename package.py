"""Assemble the Bukkit and BungeeCord suite from the release worktrees, not the old main checkouts."""
from pathlib import Path
from xml.etree import ElementTree
from zipfile import ZipFile, ZIP_DEFLATED

import yaml

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent
# Only these worktrees correspond to the release builds of the two game servers.
PROJECTS = {
    "CaterLibs": HERE,
    "Diting": ROOT / "Diting",
    "CaterShout": ROOT / "CaterShout",
    "CaterSworder": ROOT.parent / "mag/workspace/MagnoliaDefender",
    "CaterDefender": ROOT / "workspace/BungeeGuard",
    "CaterBCTAB": ROOT / "CaterBCTAB",
    "CaterStaff": ROOT / "CaterStaff",
    "CaterSlots": ROOT / "CaterSlots",
    "CaterChatColor": ROOT / "CaterChatColor",
    "CaterBans": ROOT / "CaterBans",
    "CaterLevels": ROOT / "CaterLevels",
    "CaterEconomy": ROOT / "CaterEconomy",
    "MiaoLobby": ROOT / "MiaoLobby",
    "CaterTokenShop": ROOT / "CaterTokenShop",
    "MiaoSkyCore": ROOT / "_wt/msc-release",
    "NoahArk": ROOT / "NoahArk-release",
    "DeathRun": ROOT / "MiaoDeathRun",
    "MLGRush": ROOT / "MiaoMLGRush",
}
PROXY = {"CaterDefender", "CaterStaff", "CaterBCTAB"}
OPTIONAL = {"CaterSworder", "CaterShout"}
STANDALONE = {"CaterSlots", "CaterChatColor"}
PROVIDERS = {"Diting", "CaterBans", "CaterLevels", "CaterEconomy"} | OPTIONAL
REQUIRED = {
    "NoahArk": {
        "com/noahark/bounty/BountyModule.class",
        "com/noahark/jei/JeiNetty.class",
        "com/noahark/core/CaterOperationClient.class",
    },
    "MiaoSkyCore": {
        "top/miaomc/skycore/bank/CaterLedger.class",
        "top/miaomc/skycore/tutorial/TutorialActions.class",
    },
    "CaterLibs": {
        "cn/miaomc/caterlibs/economy/Operation$Receipt.class",
        "cn/miaomc/caterlibs/security/Defender.class",
        "cn/miaomc/caterlibs/security/Sworder.class",
        "cn/miaomc/caterlibs/shout/InviteRoomProvider.class",
    },
    "CaterShout": {"bungee.yml", "cn/miaomc/catershout/bungee/RoomRouter.class",
                   "cn/miaomc/catershout/bukkit/RoomInvites.class"},
    "CaterSworder": {"io/github/cleanroom/magnoliadefender/CaterServices.class"},
    "Diting": {"cn/miaomc/diting/StartupBanner.class"},
    "CaterBans": {"bungee.yml"},
    "CaterLevels": {"bungee.yml"},
}
OLD_APIS = ("cn/miaomc/diting/api/", "cater/reruna/caterlevels/paper/api/", "cn/miaomc/catereconomy/api/")


def release(name, project):
    if name == "CaterBCTAB":
        version = (project / "VERSION").read_text().strip()
        return version, project / "dist" / f"{name}-{version}.jar"
    pom = project / "pom.xml"
    if pom.exists():
        model = ElementTree.parse(pom)
        version = model.findtext("{*}version")
        jar = model.findtext("{*}build/{*}finalName", model.findtext("{*}artifactId") + "-${project.version}").replace("${project.version}", version)
        return version, project / "target" / (jar + ".jar")
    version = yaml.safe_load((project / "src/main/resources/plugin.yml").read_bytes())["version"]
    folder = "out" if name in ("DeathRun", "MLGRush") else "target"
    return version, project / folder / (name + ".jar")


def validate(name, version, path):
    with ZipFile(path) as jar:
        meta = yaml.safe_load(jar.read("bungee.yml" if name in PROXY else "plugin.yml"))
        entries = set(jar.namelist())
        if "bungee.yml" in entries and yaml.safe_load(jar.read("bungee.yml"))["version"] != version:
            raise ValueError(f"{path}: BungeeCord version does not match {version}")
    if meta["name"] != name or meta["version"] != version:
        raise ValueError(f"{path}: unexpected plugin {meta['name']} {meta['version']}")
    missing = REQUIRED.get(name, set()) - entries
    if missing:
        raise ValueError(f"{path}: missing release modules {sorted(missing)}")
    if name not in PROXY and name not in STANDALONE and name != "CaterLibs":
        key = "softdepend" if name in OPTIONAL else "depend"
        if "CaterLibs" not in meta.get(key, []):
            raise ValueError(f"{path}: missing CaterLibs {key}")
    for entry in entries:
        if not entry.endswith(".class"):
            continue
        if entry.startswith("cn/miaomc/caterlibs/") != (name == "CaterLibs"):
            raise ValueError(f"{path}: incorrectly bundled {entry}")
        if entry.startswith(OLD_APIS) or entry.endswith(("DitingAPI.class", "CaterEconomyAPI.class", "CaterLevelsAPI.class")):
            raise ValueError(f"{path}: legacy API {entry}")
        if any(test in entry for test in ("CheckVisit", "CheckServices", "ReviewInput")):
            raise ValueError(f"{path}: test fixture {entry}")


def main():
    plugins = {name: release(name, project) for name, project in PROJECTS.items()}
    for name, (version, path) in plugins.items():
        validate(name, version, path)
        print(f"{name} {version}")
    dest = HERE / "target" / f"CaterLibs-{plugins['CaterLibs'][0]}-suite.zip"
    staging = dest.with_suffix(".tmp")
    with ZipFile(staging, "w", ZIP_DEFLATED, compresslevel=4) as bundle:
        bundle.write(HERE / "README.md", "README.md")
        for name, (_, path) in plugins.items():
            if name in PROXY:
                folder = "proxy/"
            elif name in PROVIDERS:
                folder = "providers/"
            elif name in STANDALONE:
                folder = "bukkit/"
            else:
                folder = "" if name == "CaterLibs" else "games/"
            bundle.write(path, folder + path.name)
    staging.replace(dest)
    print(f"{dest}: {len(plugins)} plugins")


if __name__ == "__main__":
    main()
