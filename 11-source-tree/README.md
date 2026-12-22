# 11 · Đọc source tree và tìm đúng project

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 15](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=15) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=12)

[Source tree](../tu-dien/README.md#source-tree) là cây thư mục chứa mã nguồn và cấu hình. [AOSP](../tu-dien/README.md#aosp) (Android Open Source Project) gồm nhiều [project](../tu-dien/README.md#project), mỗi dự án thường là một kho do [Git](../tu-dien/README.md#git) quản lý lịch sử. Công cụ [Repo](../tu-dien/README.md#repo) phối hợp các kho này để tạo [checkout](../tu-dien/README.md#checkout).

Từ [manifest](../tu-dien/README.md#manifest) nghĩa là bản khai. Với Repo, nó liệt kê các kho và phiên bản. Với ứng dụng, [AndroidManifest.xml](../tu-dien/README.md#androidmanifestxml) mô tả thành phần và quyền. Với [VINTF](../tu-dien/README.md#vintf) (Vendor Interface), nó khai báo giao diện mà một phía cung cấp.

**Đọc bản đồ thư mục.** [API](../tu-dien/README.md#api) (Application Programming Interface) là giao diện lập trình. [system_server](../tu-dien/README.md#system_server) là process chứa các dịch vụ Android. [Binder](../tu-dien/README.md#binder) chuyển lời gọi giữa process. Mã [native](../tu-dien/README.md#native) chạy trực tiếp theo kiến trúc của bộ xử lý [CPU](../tu-dien/README.md#cpu) (Central Processing Unit). [runtime](../tu-dien/README.md#runtime) là môi trường thực thi. [init](../tu-dien/README.md#init) khởi tạo hệ thống và [policy](../tu-dien/README.md#policy) là tập quy tắc kiểm soát truy cập.

Một contract là quy ước hai bên phải tuân thủ, ví dụ [HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer). [Cuttlefish](../tu-dien/README.md#cuttlefish) là thiết bị Android ảo. [product](../tu-dien/README.md#product) chọn thành phần cho [board](../tu-dien/README.md#board). Android bên trong VM gọi là [guest](../tu-dien/README.md#guest). Thư mục [libcore](../tu-dien/README.md#libcore) chứa thư viện lõi Java. [Car API](../tu-dien/README.md#car-api) cho ứng dụng truy cập chức năng xe thông qua dịch vụ [CarService](../tu-dien/README.md#carservice). [Make](../tu-dien/README.md#make) và [Soong](../tu-dien/README.md#soong) là các công cụ xử lý quy tắc build, tức quy trình tạo phần mềm từ mã nguồn.

| Khi cần tìm | Điểm bắt đầu |
|---|---|
| API Java, system_server | [frameworks/base](../../frameworks/base/) |
| Binder native, thư viện C, runtime | [frameworks/native](../../frameworks/native/), [bionic](../../bionic/), [art](../../art/), [libcore](../../libcore/) |
| init và policy | [system/core](../../system/core/), [system/sepolicy](../../system/sepolicy/) |
| Contract, cấu hình thiết bị | [hardware/interfaces](../../hardware/interfaces/), [Cuttlefish](../../device/google/cuttlefish/) |
| Car API và app | [CarService](../../packages/services/Car/), [Car apps](../../packages/apps/Car/) |
| Luật build | [Make](../../build/make/), [Soong](../../build/soong/) |

[![Một checkout có nhiều project Git](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Một checkout có nhiều project Git*

## Thực hành trên mã nguồn

`git -C` chọn kho. `--show-toplevel` in thư mục gốc, [HEAD](../tu-dien/README.md#head) chỉ phiên bản hiện tại. Tên `automotive.vehicle.cf` dẫn đến [module](../tu-dien/README.md#module) của [VHAL](../tu-dien/README.md#vhal) (Vehicle Hardware Abstraction Layer). [AndroidProducts.mk](../tu-dien/README.md#androidproductsmk) đăng ký sản phẩm, [Android.bp](../tu-dien/README.md#androidbp) mô tả module.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg 'default revision=|path="(device/google/cuttlefish|packages/services/Car)"' .repo/manifests/default.xml
git -C device/google/cuttlefish rev-parse --show-toplevel HEAD
git -C packages/services/Car rev-parse --show-toplevel HEAD
rg -n 'com.android.hardware.automotive.vehicle.cf' device/google/cuttlefish -g '*.mk' -g Android.bp
rg -n 'AndroidProducts.mk|FindNamedAt\("\.", "Android.bp"' build/soong/ui/build/finder.go
```

**Đọc kết quả.** Từ tên module VHAL lần đến nơi chọn module, nơi định nghĩa và tên [binary](../tu-dien/README.md#binary). Nhìn sự khác nhau giữa phạm vi tìm AndroidProducts.mk và Android.bp. Đó là lý do bộ mẫu dùng đuôi .in cho file build.

Hình lần từ product qua gói hệ thống [APEX](../tu-dien/README.md#apex) (Android Pony EXpress) tới mã triển khai. `binaries` liệt kê tệp thực thi, `srcs` liệt kê tệp nguồn và `AServiceManager_addService` đăng ký một [instance](../tu-dien/README.md#instance). Bước cuối ghi mã phiên bản Git, thường gọi là [SHA](../tu-dien/README.md#sha) (Secure Hash Algorithm) theo tên họ thuật toán băm.

[![Lần từ tên module tới mã VHAL](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Lần từ tên module tới mã VHAL*

Thử lần ngược từ VehicleService.cpp để tìm product chọn module chứa binary này.

**Bài nộp.** Chọn một file app và một file HAL. Ghi thư mục gốc từng dự án, SHA, [symbol](../tu-dien/README.md#symbol) và cách hai bên liên hệ. Nếu `git status` tại gốc AOSP lỗi, thử `git -C` đúng project. Thư mục mới trong vendor/mybrand hay docs chưa chắc thuộc project mà repo status theo dõi.

---

**Mở mã nguồn** · [finder.go](../../build/soong/ui/build/finder.go)

[← VINTF, manifest và compatibility matrix](../10-vintf/README.md) · [Mục lục](../README.md) · [Soong, Kati và Ninja →](../12-soong-kati-ninja/README.md)
