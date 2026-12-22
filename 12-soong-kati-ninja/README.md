# 12 · Soong, Kati và Ninja

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 16](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=16) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=13)

Khi gọi [m](../tu-dien/README.md#m-build), hàm yêu cầu [build](../tu-dien/README.md#build), bạn khởi động công việc của ba công cụ.

- [Soong](../tu-dien/README.md#soong) đọc tệp [Android.bp](../tu-dien/README.md#androidbp) theo cú pháp [Blueprint](../tu-dien/README.md#blueprint). Một [module](../tu-dien/README.md#module) như thư viện có thể có nhiều [variant](../tu-dien/README.md#variant) cho [host](../tu-dien/README.md#host) và [device](../tu-dien/README.md#device), hoặc cho [system](../tu-dien/README.md#system) và [vendor](../tu-dien/README.md#vendor).
- [Kati](../tu-dien/README.md#kati) xử lý các quy tắc [Make](../tu-dien/README.md#make), gồm [product](../tu-dien/README.md#product) và quy tắc đóng gói.
- [Ninja](../tu-dien/README.md#ninja) chạy các tác vụ cần thiết. Trong đồ thị build, một tác vụ biến đầu vào thành đầu ra và có thể cần kết quả của tác vụ khác. Quan hệ cần đến đó gọi là [dependency](../tu-dien/README.md#dependency).

[![Hai nguồn quy tắc cùng tạo đồ thị build](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Hai nguồn quy tắc cùng tạo đồ thị build*

## Thực hành trên mã nguồn

Trong module [CarSettings](../tu-dien/README.md#carsettings), [static_libs](../tu-dien/README.md#static_libs) chỉ thư viện được ghép vào kết quả. [libs](../tu-dien/README.md#libs) thêm lớp Java để biên dịch. Với [native](../tu-dien/README.md#native), [shared_libs](../tu-dien/README.md#shared_libs) chỉ thư viện dùng chung. `libinit` là thư viện cho chương trình khởi tạo Android.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'runSoong|runKatiBuild|runNinja|createCombined' build/soong/ui/build/build.go
rg -n 'name: "CarSettings(-core)?"|static_libs:|libs:|overrides:' packages/apps/Car/Settings/Android.bp | head -15
rg -n 'name: "libinit"|name: "init_second_stage"|static_libs: \["libinit"\]' system/core/init/Android.bp
ls out/combined-*.ninja
```

**Đọc kết quả.** CarSettings-core đóng góp code vào app qua static_libs. Một mục libs cung cấp [classpath](../tu-dien/README.md#classpath) khi biên dịch, cần xác định ai cung cấp lớp khi chạy. Với native, static_libs và shared_libs quyết định cách liên kết. Đưa một [binary](../tu-dien/README.md#binary) vào [PRODUCT_PACKAGES](../tu-dien/README.md#product_packages) giải quyết câu hỏi cài đặt cho sản phẩm. Nó không tự khai báo các thư viện dùng khi biên dịch.

Trong sơ đồ, [APK](../tu-dien/README.md#apk) (Android Package) là tệp ứng dụng, [image](../tu-dien/README.md#image) có thể chứa nhiều APK cùng các file cấu hình và [guest](../tu-dien/README.md#guest) là VM chạy bản Android được triển khai từ bộ image này. Boot nghĩa là khởi động máy.

[![Điều gì cần để đưa CarSettings vào image?](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Điều gì cần để đưa CarSettings vào image?*

Hai nhánh phía trên cùng cần thiết. Hãy dự đoán hệ quả khi product bỏ CarSettings nhưng module vẫn còn trong source.

## Sau khi chọn cấu hình ở Lab 1

Hàm [lunch](../tu-dien/README.md#lunch) chọn cấu hình. `-j2` giới hạn số tác vụ song song, [ANDROID_PRODUCT_OUT](../tu-dien/README.md#android_product_out) là thư mục kết quả cho máy đích.

```bash
m -j2 CarSettings
find "$ANDROID_PRODUCT_OUT" -name CarSettings.apk
```

**Tự kiểm.** Tại sao có thể thấy nhiều đường dẫn APK? Tách tệp trung gian trong obj hoặc [intermediates](../tu-dien/README.md#intermediates) với cây cài đặt. Ghi thêm đường dẫn gói do `pm path` trả về ở chương 0. Nếu đã từng build module riêng, file có thể còn sót. Dùng `installed-files` để xem những tệp đã cài và VM vừa khởi động để kiểm chứng.

---

**Mở mã nguồn** · [build.go](../../build/soong/ui/build/build.go) · [Android.bp](../../system/core/init/Android.bp)

[← Đọc source tree và tìm đúng project](../11-source-tree/README.md) · [Mục lục](../README.md) · [Chọn Android.bp hay Make →](../13-bp-mk/README.md)
