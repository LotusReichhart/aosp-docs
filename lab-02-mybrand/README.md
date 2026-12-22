# Lab 2 · Tạo product MyBrand kế thừa Cuttlefish

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 20](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=20) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=17)

**Đích đến.** [MyBrand](../tu-dien/README.md#mybrand) là thương hiệu giả định. Quá trình tạo bản phần mềm gọi là [build](../tu-dien/README.md#build). [product](../tu-dien/README.md#product) mới thay model và chọn hai [module](../tu-dien/README.md#module). Cấu hình [board](../tu-dien/README.md#board), kiến trúc và [kernel](../tu-dien/README.md#kernel) vẫn kế thừa từ [baseline](../tu-dien/README.md#baseline) của VM [Cuttlefish](../tu-dien/README.md#cuttlefish).

[AndroidProducts.mk](../tu-dien/README.md#androidproductsmk) đăng ký tên sản phẩm. Đuôi `.in` đánh dấu tệp mẫu, chưa được hệ thống build dùng trực tiếp. Đọc [AndroidProducts.mk.in](mau/cf_auto/AndroidProducts.mk.in) rồi [mybrand_auto.mk.in](mau/cf_auto/mybrand_auto.mk.in). Mẫu có cả ứng dụng và RRO [RRO](../tu-dien/README.md#rro) (Runtime Resource Overlay) để không tham chiếu module chưa khai báo.

Trong cây tệp, [Activity](../tu-dien/README.md#activity) quản lý màn hình, [Service](../tu-dien/README.md#service) cung cấp chức năng nội bộ, [AIDL](../tu-dien/README.md#aidl) (Android Interface Definition Language) mô tả giao diện gọi giữa các process. [resource](../tu-dien/README.md#resource) là tài nguyên như chuỗi tiêu đề, [overlay](../tu-dien/README.md#overlay) thay giá trị đó và [manifest](../tu-dien/README.md#manifest) khai báo gói. [script](../tu-dien/README.md#script) là tệp lệnh tự động hóa các bước này.

```text
device/mybrand/cf_auto/
  AndroidProducts.mk             đăng ký tên với build
  mybrand_auto.mk                kế thừa board, chọn app và overlay
vendor/mybrand/aaos_lab/
  PlatformInfo/                  Activity, service, AIDL và resource gốc
  Theme/                         manifest RRO và bản đồ resource
```

[Script tạo mẫu](tao-mau.py) · [Script kiểm tra](kiem-tra.sh) · [Mở thư mục mẫu](mau/)

`vsoc_x86_64_only` là tên thiết bị ảo được kế thừa từ [PRODUCT_DEVICE](../tu-dien/README.md#product_device). [BoardConfig.mk](../tu-dien/README.md#boardconfigmk) là cấu hình phần cứng. [MyBrandPlatformInfo](../tu-dien/README.md#mybrandplatforminfo) là ứng dụng, [MyBrandThemeOverlay](../tu-dien/README.md#mybrandthemeoverlay) là gói thay tiêu đề. [AAOS](../tu-dien/README.md#aaos) (Android Automotive OS) là Android dành cho xe. [PRODUCT_PACKAGES](../tu-dien/README.md#product_packages) liệt kê module của sản phẩm và [OUT_DIR](../tu-dien/README.md#out_dir) chọn thư mục lưu kết quả build.

[![MyBrand giữ lại gì từ Cuttlefish?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · MyBrand giữ lại gì từ Cuttlefish?*

## Thực hành trên mã nguồn

Chạy phép thử độc lập ở [root](../tu-dien/README.md#root). Script dùng [prebuilt](../tu-dien/README.md#prebuilt) trong dự án mã nguồn mở [AOSP](../tu-dien/README.md#aosp) (Android Open Source Project), trình biên dịch Java (`javac`) của bộ công cụ [JDK](../tu-dien/README.md#jdk) (Java Development Kit) và thư mục tạm. Lệnh Python mặc định chỉ liệt kê file đích, sẽ báo dừng nếu đích đã tồn tại.

```bash
bash docs/lab-02-mybrand/kiem-tra.sh
python3 docs/lab-02-mybrand/tao-mau.py
```

**Đọc kết quả.** Có 11 tệp dự kiến. Kiểm tra độc lập gồm [Blueprint](../tu-dien/README.md#blueprint), liên kết tài nguyên, sinh mã AIDL và biên dịch Java. Hai gói lớp [JAR](../tu-dien/README.md#jar) (Java Archive) là android.jar và android.car.jar cung cấp khai báo [API](../tu-dien/README.md#api) (Application Programming Interface) cấp 36. Bước này chưa kiểm chứng đầy đủ hệ build [Soong](../tu-dien/README.md#soong), [class loader](../tu-dien/README.md#class-loader), chữ ký, [idmap](../tu-dien/README.md#idmap) hay hành vi [runtime](../tu-dien/README.md#runtime).

`--apply` yêu cầu tạo tệp thật. `source` nạp môi trường, [lunch](../tu-dien/README.md#lunch) chọn sản phẩm. `TARGET_DEVICE` cho biết tên thiết bị, `PRODUCT_MODEL` cho biết tên mẫu máy.

[![Tạo product từ mẫu trong docs](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Tạo product từ mẫu trong docs*

Dừng ở bước 2 để xem trước. Bước 3 là lúc script bắt đầu tạo tệp ngoài docs.

## Tạo mã khi sẵn sàng thực hành

Chỉ bước dưới có --apply. Nó tạo `device/mybrand/cf_auto` và `vendor/mybrand/aaos_lab`, bỏ đuôi .in, từ chối đích có sẵn. Sửa bản đã tạo khi làm bài. Không chạy lại để cập nhật. Kiểm tra tên module trùng nếu đã tự làm MyBrand ở nơi khác.

```bash
python3 docs/lab-02-mybrand/tao-mau.py --apply
```

Trong **phiên lệnh [Bash](../tu-dien/README.md#bash) (Bourne Again Shell) mới**, chọn thư mục đầu ra out riêng khi có đủ dung lượng cho một build nữa. Dòng `export` đặt biến môi trường và dưới dùng thư mục trong out có sẵn. Nếu không đủ chỗ, hoãn việc build toàn bộ hoặc dùng ổ khác đủ dung lượng. Không dùng lại thư mục baseline nếu muốn giữ nguyên các image để đối chiếu.

```bash
export OUT_DIR="$PWD/out/mybrand"
source build/envsetup.sh
lunch mybrand_auto-bp2a-eng
```

Chỉ khi lunch thành công, chạy tiếp trong cùng phiên lệnh. `--dumpvars-mode` in nhóm biến, [get_build_var](../tu-dien/README.md#get_build_var) hỏi một biến và [ANDROID_PRODUCT_OUT](../tu-dien/README.md#android_product_out) là đường dẫn tới kết quả cho thiết bị.

```bash
build/soong/soong_ui.bash --dumpvars-mode --vars="TARGET_DEVICE PRODUCT_NAME PRODUCT_BRAND PRODUCT_MODEL TARGET_KERNEL_PATH TARGET_COPY_OUT_PRODUCT"
get_build_var PRODUCT_PACKAGES | tr ' ' '\n' | grep '^MyBrand'
echo "$ANDROID_PRODUCT_OUT"
```

**Đạt** khi thấy mybrand_auto, MyBrand AAOS Lab, vsoc_x86_64_only, MyBrandPlatformInfo và MyBrandThemeOverlay. Nếu product lạ, kiểm tra AndroidProducts.mk có trong `$OUT_DIR/.module_paths/AndroidProducts.mk.list`. Nếu thiếu module, xem danh sách tệp module Android.bp.list và lỗi khai báo trong [log](../tu-dien/README.md#log).

**Quay lại.** Mở shell mới và chọn baseline như Lab 1. Để bỏ đăng ký mẫu hoàn toàn, sau khi dừng build hãy chuyển riêng hai thư mục mới ra ngoài [checkout](../tu-dien/README.md#checkout), giữ lại bản sửa của bạn. Đổi tên folder nhưng để Android.bp bên trong cây vẫn có thể bị Soong quét.

---

**Mở mã nguồn** · [product.mk](../../build/make/core/product.mk)

[← Baseline Cuttlefish AAOS](../lab-01-cuttlefish/README.md) · [Mục lục](../README.md) · [Đóng gói Dashboard vào product.img →](../lab-03-platform-info/README.md)
