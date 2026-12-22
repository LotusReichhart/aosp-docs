# Lab 1 · Baseline Cuttlefish AAOS

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 19](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=19) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=16)

**Đích đến.** Tạo [baseline](../tu-dien/README.md#baseline) của [Cuttlefish](../tu-dien/README.md#cuttlefish), thiết bị Android ảo, chạy [AAOS](../tu-dien/README.md#aaos) (Android Automotive OS), hệ điều hành Android cho xe. Ghi lại [UI](../tu-dien/README.md#ui) (User Interface), [fingerprint](../tu-dien/README.md#fingerprint), [user](../tu-dien/README.md#user) và [log](../tu-dien/README.md#log). Nếu chưa thể [boot](../tu-dien/README.md#boot), vẫn làm được phần đọc mã nguồn và kiểm tra mẫu ở Lab 2.

**Đọc sơ đồ từ ngoài vào trong.** Máy thật chạy Linux là [host](../tu-dien/README.md#host). [VMM](../tu-dien/README.md#vmm) (Virtual Machine Monitor) dùng [KVM](../tu-dien/README.md#kvm) (Kernel-based Virtual Machine) của Linux để chạy [VM](../tu-dien/README.md#vm) (Virtual Machine). Android bên trong là [guest](../tu-dien/README.md#guest), có [kernel](../tu-dien/README.md#kernel) và [framework](../tu-dien/README.md#framework) riêng. `adb shell` dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để chạy lệnh trong Android.

Trong hình, [backend](../tu-dien/README.md#backend) là phần mô phỏng thiết bị phía host. Hai bên có thể cùng kiến trúc [x86_64](../tu-dien/README.md#x86_64) nhưng khác [filesystem](../tu-dien/README.md#filesystem). [CPU](../tu-dien/README.md#cpu) (Central Processing Unit) thực thi lệnh máy, [RAM](../tu-dien/README.md#ram) (Random Access Memory) giữ mã và dữ liệu đang dùng. `uname -r` cho biết phiên bản nhân.

[![Android chạy ở đâu trong Cuttlefish?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Android chạy ở đâu trong Cuttlefish?*

## Thực hành trên mã nguồn

Công cụ quản lý phiên bản [Git](../tu-dien/README.md#git) kiểm tra nhãn phiên bản. [AndroidProducts.mk](../tu-dien/README.md#androidproductsmk) đăng ký sản phẩm. [bp2a](../tu-dien/README.md#bp2a) là tên cấu hình phát hành. `df` xem đĩa, `free` xem RAM, `id` xem nhóm. `test -r` và `test -w` hỏi quyền đọc và ghi.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm những dòng khớp mẫu trong các tệp đã chọn.

```bash
git -C device/google/cuttlefish describe --tags --exact-match
rg 'aosp_cf_x86_64_auto:' device/google/cuttlefish/AndroidProducts.mk
cat build/release/release_configs/bp2a.textproto
df -h .
free -h
id -nG
if test -r /dev/kvm && test -w /dev/kvm; then echo 'KVM có quyền đọc và ghi'; else echo 'Kiểm tra host trước khi boot'; fi
```

Kiểm tra [tài nguyên build](https://source.android.com/docs/setup/start/requirements) và [thiết lập host, nhóm, KVM](https://source.android.com/docs/devices/cuttlefish/get-started). KVM cần cho bước chạy VM thông thường trên host này. Bạn có thể biên dịch trước khi có KVM. Công cụ [Repo](../tu-dien/README.md#repo) quản lý nhiều kho mã. Không cần khởi tạo (`repo init`) hoặc đồng bộ (`repo sync`) lại chỉ để học. Không đổi tham số kernel Linux toàn máy qua [sysctl](../tu-dien/README.md#sysctl) theo ghi chú cũ.

Trong sơ đồ, [lunch](../tu-dien/README.md#lunch) chọn cấu hình, [eng](../tu-dien/README.md#eng) là biến thể phát triển, [build](../tu-dien/README.md#build) là quá trình tạo bộ [image](../tu-dien/README.md#image) để chạy Android trên VM, [launch_cvd](../tu-dien/README.md#launch_cvd) khởi động VM. [CVD](../tu-dien/README.md#cvd) (Cuttlefish Virtual Device) nghĩa là thiết bị ảo Cuttlefish. `serial` là mã để ADB chọn đúng thiết bị. `sys.boot_completed` là cờ báo khởi động xong.

[![Kiểm tra baseline trước khi tùy biến](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Kiểm tra baseline trước khi tùy biến*

Đi xuống theo các nhánh Có. Nếu chưa có VM, ghi lại bước đầu tiên chưa kiểm tra được.

## Build trên máy đủ tài nguyên

Mở phiên lệnh [Bash](../tu-dien/README.md#bash) (Bourne Again Shell) mới ở [root](../tu-dien/README.md#root) sau khi cài công cụ host và đăng nhập lại nếu đổi nhóm. `source build/envsetup.sh` nạp các hàm hỗ trợ. Hàm [m](../tu-dien/README.md#m-build) chạy build và có thể mất nhiều giờ. -j2 là điểm khởi đầu thận trọng với RAM hiện có, không bảo đảm tránh thiếu bộ nhớ. Đọc chương 17 nếu build trước đó đã dừng.

```bash
source build/envsetup.sh
lunch aosp_cf_x86_64_auto-bp2a-eng && m -j2
```

Chỉ đi tiếp khi build kết thúc thành công. Kiểm tra [ANDROID_HOST_OUT](../tu-dien/README.md#android_host_out) (thư mục công cụ host) và [ANDROID_PRODUCT_OUT](../tu-dien/README.md#android_product_out) (đầu ra thiết bị). `boot.img` chứa kernel dùng khi khởi động, [super](../tu-dien/README.md#super) chứa logical partition và [vbmeta](../tu-dien/README.md#vbmeta) là dữ liệu xác minh. Nếu thiếu, dừng trước bước khởi chạy.

```bash
echo "$ANDROID_HOST_OUT" "$ANDROID_PRODUCT_OUT"
ls -lh "$ANDROID_HOST_OUT/bin/launch_cvd" "$ANDROID_PRODUCT_OUT"/{boot,super,vbmeta}.img
command -v adb
```

## Chạy từ cây đã build

Dùng một [instance](../tu-dien/README.md#instance) dành riêng cho bài trên host đang rảnh. `--daemon` cho phép máy chạy nền. Nếu đã có instance, kiểm tra người sở hữu và trạng thái trước, tránh ghi đè dữ liệu. Không trộn [bundle](../tu-dien/README.md#bundle) tải ngoài với image của bản r2.

```bash
"$ANDROID_HOST_OUT/bin/launch_cvd" --daemon
adb devices -l
```

Nếu có nhiều thiết bị, đặt biến chọn thiết bị [ANDROID_SERIAL](../tu-dien/README.md#android_serial) theo [hướng dẫn chung](../README.md) trước khi tiếp tục. Mở UI theo địa chỉ công cụ khởi chạy in ra. Trên guest, [getprop](../tu-dien/README.md#getprop) đọc thuộc tính, [am](../tu-dien/README.md#am) hỏi người dùng hiện tại và [pm](../tu-dien/README.md#pm) liệt kê tính năng. Đợi đến khi có ADB rồi kiểm tra lại cho tới khi boot_completed bằng 1.

```bash
adb shell getprop sys.boot_completed
adb shell getprop ro.build.fingerprint
adb shell am get-current-user
adb shell pm list features | grep automotive
```

## Lưu đối chứng

`mktemp -d` tạo thư mục riêng. `repo manifest -r` ghi bản khai kho mã kèm phiên bản. [logcat](../tu-dien/README.md#logcat) đọc log Android. Dấu `>` chuyển kết quả vào tệp.

```bash
evidence=$(mktemp -d "$HOME/aaos-baseline.XXXXXX")
echo "$evidence"
repo manifest -r -o "$evidence/manifest.xml"
adb shell getprop ro.build.fingerprint > "$evidence/fingerprint.txt"
adb logcat -b events -d > "$evidence/events.log"
```

**Đạt** khi thấy UI hoạt động, có tính năng dành cho xe (automotive), ADB đúng serial và fingerprint khớp cấu hình đã chọn. Ghi thêm tên mẫu máy và ngày build. Trước khi chuyển [product](../tu-dien/README.md#product), dừng đúng VM lab vừa tạo bằng `"$ANDROID_HOST_OUT/bin/stop_cvd"` trong cùng môi trường. Tệp [userdata.img](../tu-dien/README.md#userdataimg) cung cấp dữ liệu cho `userdata` trên VM. Dừng VM không tự xóa [userdata](../tu-dien/README.md#userdata), ứng dụng hay [overlay](../tu-dien/README.md#overlay) đã lưu.

---

**Mở mã nguồn** · [envsetup.sh](../../build/envsetup.sh) · [aosp_cf.mk](../../device/google/cuttlefish/vsoc_x86_64_only/auto/aosp_cf.mk)

[← Product, device, board và lunch](../14-product-lunch/README.md) · [Mục lục](../README.md) · [Tạo product MyBrand kế thừa Cuttlefish →](../lab-02-mybrand/README.md)
