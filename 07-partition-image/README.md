# 07 · Partition, image và mount point

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 11](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=11) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=8)

**Tại sao trên máy build có `product.img`, còn khi vào Android lại thấy `/product`?** Hãy theo dõi ứng dụng MyBrand qua ba bước.

1. **Build.** Bạn chọn [module](../tu-dien/README.md#module) ứng dụng cho sản phẩm. Trong [file mẫu](../lab-02-mybrand/mau/PlatformInfo/Android.bp.in), [product_specific](../tu-dien/README.md#product_specific) cho biết ứng dụng thuộc phần [product](../tu-dien/README.md#product). Với cấu hình có `product` riêng, hệ thống build đưa [APK](../tu-dien/README.md#apk) (Android Package) cùng các file khác vào `product.img`. **[Image](../tu-dien/README.md#image) này đại diện cho toàn bộ nội dung đã chuẩn bị cho `product` ở lần build đó.**
2. **Triển khai.** Trên thiết bị, [partition](../tu-dien/README.md#partition) `product` là phần dung lượng dành để lưu nội dung ấy. Trong cấu hình Cuttlefish của bài, `product` là một [logical partition](../tu-dien/README.md#logical-partition). Android dùng thông tin trong [super](../tu-dien/README.md#super) để xác định những khối dữ liệu nào thuộc về `product`.
3. **[Boot](../tu-dien/README.md#boot).** Android ánh xạ các khối đó thành một [block device](../tu-dien/README.md#block-device), rồi [mount](../tu-dien/README.md#mount) [filesystem](../tu-dien/README.md#filesystem) tại `/product`. Từ đây, chương trình có thể dùng đường dẫn bắt đầu bằng `/product/` để đọc các file. Thư mục `/product` đóng vai trò [mount point](../tu-dien/README.md#mount-point).

Trong hình, [MyBrandPlatformInfo](../tu-dien/README.md#mybrandplatforminfo) là tên module ứng dụng mẫu. Trong bảng, [ramdisk](../tu-dien/README.md#ramdisk) là filesystem ban đầu nạp vào bộ nhớ, còn [header](../tu-dien/README.md#header) là phần đầu mô tả cấu trúc của image.

| Nhóm | Câu hỏi khi [debug](../tu-dien/README.md#debug) |
|---|---|
| boot, [init_boot](../tu-dien/README.md#init_boot), [vendor_boot](../tu-dien/README.md#vendor_boot) | [kernel](../tu-dien/README.md#kernel), ramdisk chung và ramdisk riêng của nhà cung cấp nằm ở đâu trong từng loại image? |
| [system](../tu-dien/README.md#system), [system_ext](../tu-dien/README.md#system_ext), product | Thành phần thuộc nền tảng, mở rộng gắn chặt hay tùy biến sản phẩm? |
| [vendor](../tu-dien/README.md#vendor), odm, `*_dlkm` | Phần nào phụ thuộc [SoC](../tu-dien/README.md#soc) (System on Chip) hay [board](../tu-dien/README.md#board)? [ODM](../tu-dien/README.md#odm) (Original Design Manufacturer) chỉ nhà thiết kế gốc. [DLKM](../tu-dien/README.md#dlkm) (Dynamically Loadable Kernel Module) là module nhân nạp động. |
| [vbmeta](../tu-dien/README.md#vbmeta), super, [userdata](../tu-dien/README.md#userdata) | Đâu là [metadata](../tu-dien/README.md#metadata) phục vụ xác minh, đâu là vùng chứa logical partition, đâu là dữ liệu người dùng? |

[![Bên trong vùng chứa super](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Bên trong vùng chứa super*

## Thực hành trên mã nguồn

Bảng [fstab](../tu-dien/README.md#fstab) (File System Table) quy định cách gắn filesystem. `logical` chỉ logical partition, `first_stage_mount` yêu cầu gắn sớm, `avb` liên quan xác minh image qua [AVB](../tu-dien/README.md#avb) (Android Verified Boot).

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
cf=device/google/cuttlefish/shared
rg -n 'BOARD_SUPER_PARTITION|DYNAMIC_PARTITIONS_PARTITION_LIST|BOARD_AVB_VBMETA_SYSTEM :=' "$cf/BoardConfig.mk"
rg -n '^product |^vendor |^system ' "$cf/config/fstab.in"
rg -n 'BUILT_PRODUCTIMAGE_TARGET :=|define build-productimage-target' build/make/core/Makefile
find out/target/product/vsoc_x86_64_only -maxdepth 1 -name '*.img' -print
```

**Đọc kết quả.** Trong Makefile, tìm `BUILT_PRODUCTIMAGE_TARGET := $(PRODUCT_OUT)/product.img`. Đây là tên tệp đầu ra. Trong fstab, đọc `product /product erofs ro` lần lượt là tên partition, điểm gắn, định dạng filesystem và chế độ chỉ đọc. Hai nhóm [dynamic partitions](../tu-dien/README.md#dynamic-partitions) đặt giới hạn dung lượng riêng. Trong fstab, tìm logical, first_stage_mount và avb. Đây là tệp mẫu, nhiều dòng cho cùng mount point có thể phục vụ filesystem khác nhau. Chỉ thấy hibernation_swap.img nghĩa là chưa thấy bộ image Android trong thư mục đang xét.

[ANDROID_PRODUCT_OUT](../tu-dien/README.md#android_product_out) trỏ tới thư mục kết quả. Các image được tạo trên [host](../tu-dien/README.md#host). Sau khi [guest](../tu-dien/README.md#guest) khởi động, dùng lệnh `pm path` của [pm](../tu-dien/README.md#pm) (Package Manager) để xem Android đang nạp ứng dụng từ đâu.

[![Từ một APK đến đường dẫn /product/app](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Từ một APK đến đường dẫn /product/app*

Đặt đường dẫn APK quan sát trên host và kết quả pm path trên guest vào hai bước tương ứng.

## Khi có VM

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell ls /dev/block/mapper
adb shell cat /proc/mounts | grep -E ' /(product|vendor|system_ext) '
adb shell df -h /product
```

**Tự kiểm.** Nếu host còn 80 [GiB](../tu-dien/README.md#gib) (Gibibyte), tương đương 81.920 [MiB](../tu-dien/README.md#mib) (Mebibyte), nhưng đóng gói product báo thiếu chỗ, kiểm tra giới hạn image, tổng nhóm logical và metadata. Dung lượng trống host và ngân sách super là hai đại lượng khác nhau.

---

**Mở mã nguồn** · [fstab.in](../../device/google/cuttlefish/shared/config/fstab.in) · [BoardConfig.mk](../../device/google/cuttlefish/shared/BoardConfig.mk)

[← Treble, GKI và ranh giới tương thích](../06-treble-gki/README.md) · [Mục lục](../README.md) · [Binder IPC và AIDL →](../08-binder-aidl/README.md)
