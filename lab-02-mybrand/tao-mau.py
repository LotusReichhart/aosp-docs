"""Copy only this lab's templates into two new directories in the checkout."""
import argparse
from pathlib import Path
import shutil

parser = argparse.ArgumentParser(description="Tạo mã MyBrand từ mẫu, mặc định chỉ liệt kê.")
parser.add_argument("--apply", action="store_true", help="Tạo thư mục và chép tệp")
args = parser.parse_args()
source = Path(__file__).resolve().parent / "mau"
root = source.parents[2]
if not (root / "build/envsetup.sh").is_file():
    parser.error("Không tìm thấy gốc AOSP")
targets = {
    "cf_auto": root / "device/mybrand/cf_auto",
    "PlatformInfo": root / "vendor/mybrand/aaos_lab/PlatformInfo",
    "Theme": root / "vendor/mybrand/aaos_lab/Theme",
}
folders = (targets["cf_auto"], targets["Theme"].parent)
for folder in folders:
    if folder.exists() or folder.is_symlink() or folder.resolve() != folder:
        parser.error(f"Dừng để tránh ghi đè hoặc đi qua symlink ở {folder}")
if args.apply:
    for folder in folders:
        folder.mkdir(parents=True)
for name, target in targets.items():
    for src in sorted((source / name).rglob("*")):
        if not src.is_file():
            continue
        dst = target / src.relative_to(source / name)
        if dst.suffix == ".in":
            dst = dst.with_suffix("")
        print(dst.relative_to(root))
        if args.apply:
            dst.parent.mkdir(parents=True, exist_ok=True)
            with src.open("rb") as inp, dst.open("xb") as out:
                shutil.copyfileobj(inp, out)
