# 14 · Product, device, board và lunch

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 18](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=18) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=15)

[lunch](../tu-dien/README.md#lunch) là hàm chọn cấu hình để [build](../tu-dien/README.md#build) Android. Hãy tách `aosp_cf_x86_64_auto-bp2a-eng` thành ba phần.

| Phần | Ý nghĩa |
|---|---|
| `aosp_cf_x86_64_auto` | [product](../tu-dien/README.md#product) xác định bản Android cần tạo cho thiết bị nào. Bài dùng hệ điều hành cho xe [AAOS](../tu-dien/README.md#aaos) (Android Automotive OS) trên VM [Cuttlefish](../tu-dien/README.md#cuttlefish) (CF) của [AOSP](../tu-dien/README.md#aosp) (Android Open Source Project), kiến trúc [x86_64](../tu-dien/README.md#x86_64) 64 bit. |
| `bp2a` | [bp2a](../tu-dien/README.md#bp2a) chọn [release config](../tu-dien/README.md#release-config) trong cây mã này. |
| `eng` | [eng](../tu-dien/README.md#eng) (Engineering) là [variant](../tu-dien/README.md#variant) dành cho phát triển. [userdebug](../tu-dien/README.md#userdebug) gần bản phát hành và hỗ trợ gỡ lỗi. [user](../tu-dien/README.md#user) ở đây chỉ kiểu bản phát hành. |

[AndroidProducts.mk](../tu-dien/README.md#androidproductsmk) đăng ký tên sản phẩm. `android-16.0.0_r2` là nhãn phiên bản của [checkout](../tu-dien/README.md#checkout). Sản phẩm chọn [device](../tu-dien/README.md#device), từ đó hệ build tìm cấu hình [board](../tu-dien/README.md#board). Nhiều sản phẩm có thể dùng chung thiết bị. Trong khi đó, công cụ quản lý nhiều kho mã [Repo](../tu-dien/README.md#repo) có thể dùng [tag](../tu-dien/README.md#tag) để [pin](../tu-dien/README.md#pin) mã nguồn. Chỉ chọn user chưa đủ điều kiện phát hành.

[![Giải mã lệnh lunch của VM AAOS](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Giải mã lệnh lunch của VM AAOS*

## Thực hành trên mã nguồn

[PRODUCT_NAME](../tu-dien/README.md#product_name) là tên trong tệp cấu hình, [PRODUCT_DEVICE](../tu-dien/README.md#product_device) là tên thiết bị, [PRODUCT_MODEL](../tu-dien/README.md#product_model) là tên mẫu máy. [BoardConfig.mk](../tu-dien/README.md#boardconfigmk) cấu hình board.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'aosp_cf_x86_64_auto:|aosp_cf_x86_64_auto-' device/google/cuttlefish/AndroidProducts.mk
rg -n '^PRODUCT_(NAME|DEVICE|MODEL)|inherit-product' device/google/cuttlefish/vsoc_x86_64_only/auto/aosp_cf.mk
cat build/release/release_config_map.textproto
ls build/release/release_configs
rg -n 'current_product_makefile|_product-spec' build/make/core/product_config.mk
```

**Đọc kết quả.** Cú pháp tên trước dấu hai chấm ánh xạ tới file .mk sau nó. Vì vậy dùng tên trong danh sách đăng ký dù PRODUCT_NAME ghi `aosp_cf_x86_64_only_auto`. File gốc đặt PRODUCT_DEVICE là vsoc_x86_64_only, từ đó chọn BoardConfig. Danh sách [COMMON_LUNCH_CHOICES](../tu-dien/README.md#common_lunch_choices) chỉ là gợi ý. [trunk_staging](../tu-dien/README.md#trunk_staging) là tên cấu hình có trong gợi ý nhưng thiếu trên cây này. `aosp_current` là tên thay thế cho bp2a trong checkout.

[get_build_var](../tu-dien/README.md#get_build_var) là hàm đọc giá trị cấu hình. [TARGET_DEVICE](../tu-dien/README.md#target_device) là tên thiết bị, [TARGET_ARCH](../tu-dien/README.md#target_arch) là kiến trúc. [MyBrand](../tu-dien/README.md#mybrand) là tên sản phẩm giả định sẽ tạo ở Lab 2. [ANDROID_PRODUCT_OUT](../tu-dien/README.md#android_product_out) trỏ tới kết quả cho thiết bị. [OUT_DIR](../tu-dien/README.md#out_dir) chọn thư mục gốc cho kết quả build.

[![Từ tên lunch đến thư mục đầu ra](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Từ tên lunch đến thư mục đầu ra*

Thử thay tên product bằng mybrand_auto. Xác định bước nào thay đổi và bước nào giữ nguyên.

## Kiểm tra cấu hình thực

Bước này ghi vào out. Kiểm tra dung lượng theo Lab 1 trước. Sau mỗi lần lunch lỗi, dừng lại để tránh build nhầm biến cũ. `source build/envsetup.sh` chạy tệp [envsetup.sh](../tu-dien/README.md#envsetupsh) để nạp các hàm vào phiên lệnh hiện tại. `--dumpvars-mode` in các biến như `TARGET_ARCH` (kiến trúc) và `TARGET_KERNEL_PATH` (đường dẫn kernel).

```bash
source build/envsetup.sh
lunch aosp_cf_x86_64_auto-bp2a-eng && build/soong/soong_ui.bash --dumpvars-mode --vars="TARGET_PRODUCT PRODUCT_NAME TARGET_DEVICE TARGET_ARCH TARGET_BUILD_VARIANT TARGET_KERNEL_PATH"
```

**Tự kiểm.** Tạo bảng so sánh [baseline](../tu-dien/README.md#baseline) và sản phẩm mẫu MyBrand sau Lab 2. Cột device và kiến trúc phải giữ nguyên. Cột model và product thay đổi. Đầu ra mặc định phụ thuộc device nên sao lưu chứng cứ trước khi chuyển product.

---

**Mở mã nguồn** · [AndroidProducts.mk](../../device/google/cuttlefish/AndroidProducts.mk) · [release_config_map.textproto](../../build/release/release_config_map.textproto) · [product_config.mk](../../build/make/core/product_config.mk)

[← Chọn Android.bp hay Make](../13-bp-mk/README.md) · [Mục lục](../README.md) · [Baseline Cuttlefish AAOS →](../lab-01-cuttlefish/README.md)
