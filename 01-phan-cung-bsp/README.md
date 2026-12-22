# 01 · Phần cứng, firmware và BSP

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 5](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=5) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=2)

[BSP](../tu-dien/README.md#bsp) (Board Support Package) cung cấp phần mềm và cấu hình để hệ điều hành chạy trên một [board](../tu-dien/README.md#board) cụ thể, chẳng hạn board của bộ điều khiển màn hình xe. Bộ này có thể gồm [firmware](../tu-dien/README.md#firmware), tức phần mềm mức thấp chạy trong thiết bị, và [driver](../tu-dien/README.md#driver), mã giúp hệ điều hành giao tiếp với từng thiết bị cụ thể.

Hai board cùng bộ xử lý [CPU](../tu-dien/README.md#cpu) (Central Processing Unit) vẫn có thể nối camera qua các [bus](../tu-dien/README.md#bus) khác nhau. Cần phân biệt hai quy ước sau.

- [ISA](../tu-dien/README.md#isa) (Instruction Set Architecture) quy định những lệnh CPU có thể thực thi.
- [ABI](../tu-dien/README.md#abi) (Application Binary Interface) quy định cách hai phần mã đã biên dịch gọi nhau, chẳng hạn nơi đặt đối số.

Cả hai đều chưa cho biết chân reset, clock hay địa chỉ thanh ghi của cảm biến. Trong hình, [SoC](../tu-dien/README.md#soc) (System on Chip) tích hợp nhiều khối xử lý trên một chip, còn [RAM](../tu-dien/README.md#ram) (Random Access Memory) lưu dữ liệu đang dùng.

[Cuttlefish](../tu-dien/README.md#cuttlefish) là thiết bị Android ảo. Máy Linux chạy công cụ ảo hóa là [host](../tu-dien/README.md#host). Android chạy bên trong là [guest](../tu-dien/README.md#guest). [backend](../tu-dien/README.md#backend) trên host có thể mô phỏng ngoại vi. Vì vậy, việc [kernel](../tu-dien/README.md#kernel) của guest nhận ra thiết bị ảo chỉ xác nhận đường đi đó.

[![Một board cần nhiều hơn CPU](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Một board cần nhiều hơn CPU*

## Thực hành trên mã nguồn

`cf` là tên biến viết gọn của Cuttlefish. [product](../tu-dien/README.md#product) xác định bản Android cần tạo cho thiết bị nào. [BoardConfig.mk](../tu-dien/README.md#boardconfigmk) mô tả phần cứng, [TARGET_ARCH](../tu-dien/README.md#target_arch) chỉ kiến trúc. [x86_64](../tu-dien/README.md#x86_64) và [arm64](../tu-dien/README.md#arm64) là hai kiến trúc 64 bit khác nhau. [prebuilt](../tu-dien/README.md#prebuilt) là tệp đã biên dịch sẵn. `virtio_blk` là driver ổ đĩa dùng chuẩn thiết bị ảo [virtio](../tu-dien/README.md#virtio).

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
cf=device/google/cuttlefish
rg -n 'PRODUCT_DEVICE|PRODUCT_MODEL|kernel.mk' "$cf/vsoc_x86_64_only/auto/aosp_cf.mk"
rg -n 'TARGET_(ARCH|CPU_ABI|NATIVE_BRIDGE)|shared/BoardConfig' "$cf/vsoc_x86_64_only/BoardConfig.mk"
rg -n 'TARGET_KERNEL_USE|TARGET_KERNEL_PATH|virtio_blk' "$cf/shared/BoardConfig.mk"
file kernel/prebuilts/6.12/x86_64/kernel-6.12
```

**Đọc kết quả.** [vsoc_x86_64_only](../tu-dien/README.md#vsoc_x86_64_only) là tên thiết bị build. [Native Bridge](../tu-dien/README.md#native-bridge) là cầu nối hỗ trợ mã [native](../tu-dien/README.md#native) của ứng dụng, tức mã đã biên dịch cho một kiến trúc CPU. `TARGET_NATIVE_BRIDGE_ARCH` có thể nhắc tới arm64 dù kernel vẫn là x86_64. Tệp kernel.mk riêng đã được đánh dấu [deprecated](../tu-dien/README.md#deprecated), nghĩa là không còn khuyến nghị dùng. Hãy theo tiếp BoardConfig chung.

[AndroidProducts.mk](../tu-dien/README.md#androidproductsmk) đăng ký tên sản phẩm `aosp_cf_x86_64_auto`. Trong [checkout](../tu-dien/README.md#checkout), [lunch](../tu-dien/README.md#lunch) chọn cấu hình rồi [get_build_var](../tu-dien/README.md#get_build_var) cho biết giá trị sau khi áp dụng các tệp cấu hình.

[![Từ tên product đến kernel của VM](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Từ tên product đến kernel của VM*

Theo từng bước và tìm đúng biến trong tệp tương ứng. Đối chiếu kiến trúc của board với đường dẫn kernel cuối cùng.

## Khi có VM

[uname](../tu-dien/README.md#uname) cho biết thông tin hệ điều hành, `-m` in kiến trúc. [getprop](../tu-dien/README.md#getprop) đọc thuộc tính hệ thống Android. `abilist` là danh sách ABI được hỗ trợ.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
uname -m
adb shell uname -m
adb shell getprop ro.product.cpu.abilist
adb shell getprop ro.product.device
```

**Bài nộp.** Ghi rõ dòng nào là host, dòng nào là guest. Nếu cả hai cùng dùng x86_64, vì sao bạn vẫn cần kiểm tra phần cứng và driver trước khi kết luận chúng có thể dùng chung [boot image](../tu-dien/README.md#image)? Khi nhận BSP camera, hãy xin [revision](../tu-dien/README.md#revision) của board, sơ đồ nối, driver, firmware và [DT](../tu-dien/README.md#dt) (Device Tree) nếu có. Nếu có, [DTB](../tu-dien/README.md#dtb) (Device Tree Blob) là cây thiết bị dạng nhị phân, [DTBO](../tu-dien/README.md#dtbo) (Device Tree Blob Overlay) là phần bổ sung cho cây đó. Xin thêm [log](../tu-dien/README.md#log) và một [reference](../tu-dien/README.md#reference) image đã chạy ổn định trên chính board đó.

---

**Mở mã nguồn** · [BoardConfig riêng](../../device/google/cuttlefish/vsoc_x86_64_only/BoardConfig.mk) · [BoardConfig chung](../../device/google/cuttlefish/shared/BoardConfig.mk)

[← Nhập môn và bản đồ hệ điều hành](../00-nhap-mon/README.md) · [Mục lục](../README.md) · [Linux kernel và system call →](../02-linux-kernel/README.md)
