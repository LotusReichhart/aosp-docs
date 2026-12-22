# 13 · Chọn Android.bp hay Make

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 17](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=17) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=14)

Tệp [Android.bp](../tu-dien/README.md#androidbp) mô tả từng [module](../tu-dien/README.md#module). [Make](../tu-dien/README.md#make) là hệ quy tắc mà Android dùng trong các tệp `.mk`. Chọn tệp theo điều bạn muốn thay đổi.

- **Tạo gì và cần gì?** Android.bp mô tả input, [dependency](../tu-dien/README.md#dependency) và [variant](../tu-dien/README.md#variant). [android_app](../tu-dien/README.md#android_app) tạo ứng dụng Android. [cc_binary](../tu-dien/README.md#cc_binary) tạo chương trình C/C++.
- **Chọn gì cho sản phẩm?** Tệp [product](../tu-dien/README.md#product) .mk chọn thành phần và kế thừa cấu hình. [PRODUCT_PACKAGES](../tu-dien/README.md#product_packages) là danh sách tên module cần đưa vào sản phẩm.
- **Chạy trên phần cứng nào?** [BoardConfig.mk](../tu-dien/README.md#boardconfigmk) cấu hình kiến trúc, [kernel](../tu-dien/README.md#kernel) và bố trí partition. `TARGET_ARCH` chọn kiến trúc đích. `BOARD_AVB_ENABLE` điều khiển việc dùng [AVB](../tu-dien/README.md#avb) (Android Verified Boot).

[Android.mk](../tu-dien/README.md#androidmk) là dạng khai báo module cũ còn dùng trong một số dự án.

[![Đặt khai báo ở tệp nào?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Đặt khai báo ở tệp nào?*

## Thực hành trên mã nguồn

Trong bài, [genrule](../tu-dien/README.md#genrule) là quy tắc sinh tệp bằng một lệnh. `srcs` chỉ đầu vào, `out` là output, `cmd` là lệnh tạo đầu ra.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'genrule|android_app|name:|cmd:' packages/apps/Car/Settings/Android.bp | head -14
rg -n 'PRODUCT_PACKAGES|CarSettings' packages/services/Car/car_product/build/car_system.mk | head -12
rg -n 'Variables|Defaults|Namespaces|Visibility' build/soong/README.md
```

**Đọc kết quả.** Tìm nơi nhận tệp được genrule tạo ra. [namespace](../tu-dien/README.md#namespace) ảnh hưởng cách tìm module, còn [visibility](../tu-dien/README.md#visibility) giới hạn ai được phụ thuộc vào nó. `PRODUCT_SOONG_NAMESPACES` giúp Make nhìn thấy module trong namespace được công cụ build [Soong](../tu-dien/README.md#soong) xuất ra.

Trong hình, [header](../tu-dien/README.md#header) là tệp khai báo C/C++ có đuôi .h. `generated_headers` khai báo phụ thuộc vào header được sinh. `include` đưa nội dung tệp vào mã khi tiền xử lý.

[![Theo dấu một thay đổi trong genrule](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Theo dấu một thay đổi trong genrule*

Tìm bước mà phiên bản genrule trong sách bỏ qua việc đọc nội dung đầu vào.

## Sửa ví dụ trang 17

Thay version.txt chứa số bằng version.h.in chứa nguyên dòng `#define BUILD_VERSION 1`. Như vậy đầu vào thực sự quyết định nội dung. Đoạn sau minh họa cách dùng một input đã khai báo. Giữ nó trong Markdown khi chưa muốn thêm module.

```bp
genrule {
    name: "mybrand_generated_header",
    srcs: ["version.h.in"],
    out: ["version.h"],
    cmd: "cat $(in) > $(out)",
}
```

Module cc_binary có thể dùng `generated_headers: ["mybrand_generated_header"]` và include version.h. Dùng `vendor: true` khi [binary](../tu-dien/README.md#binary) phải cài [vendor](../tu-dien/README.md#vendor). [vendor_available](../tu-dien/README.md#vendor_available) đặt thành `true` trên thư viện phù hợp cho phép có biến thể dùng phía vendor. Muốn file thực thi xuất hiện trong [image](../tu-dien/README.md#image) như `vendor.img`, bạn còn phải chọn module đó để cài vào bản Android.

**Tự kiểm.** Đổi số 1 thành 2. Ở mã sách, genrule có thể chạy lại nhưng output vẫn chứa 1 vì lệnh ghi hằng. Với ví dụ trên, file đầu ra thay đổi và các cạnh phụ thuộc cần được xét lại. Nếu chỉ cần chép một file cấu hình để cài, xem [prebuilt_etc](../tu-dien/README.md#prebuilt_etc), loại module cài tệp có sẵn, trước khi viết genrule.

---

**Mở mã nguồn** · [README.md](../../build/soong/README.md) · [Android.bp](../../packages/apps/Car/Settings/Android.bp)

[← Soong, Kati và Ninja](../12-soong-kati-ninja/README.md) · [Mục lục](../README.md) · [Product, device, board và lunch →](../14-product-lunch/README.md)
