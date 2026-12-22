# Lab 4 · RRO, quyền đặc biệt và System API

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 22](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=22) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=19)

**Đích đến.** [RRO](../tu-dien/README.md#rro) (Runtime Resource Overlay) là RRO khi ứng dụng đang chạy. [System API](../tu-dien/README.md#system-api) là giao diện lập trình dành cho một số nhóm ứng dụng hệ thống. API viết đầy đủ là Application Programming Interface. Bài này chỉ cần đổi tài nguyên, nên không cần gọi API đặc biệt.

Trên [AAOS](../tu-dien/README.md#aaos) (Android Automotive OS), ta đổi tiêu đề từ Platform Info sang MyBrand AAOS rồi hoàn nguyên trong cùng [user](../tu-dien/README.md#user). `string/dashboard_title` là tên tài nguyên chứa tiêu đề. Chuỗi tiêu đề là một [resource](../tu-dien/README.md#resource). Mỗi tài nguyên có một [ID](../tu-dien/README.md#id) (Identifier).

Android dùng bảng ánh xạ [idmap](../tu-dien/README.md#idmap) để tìm [overlay](../tu-dien/README.md#overlay) cho ID gốc. Mã Java của [Activity](../tu-dien/README.md#activity) vẫn gọi `getString` với cùng ID. Vì thế bạn có thể đổi chữ mà không biên dịch lại Java.

[![Cùng một Activity, hai tiêu đề](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Cùng một Activity, hai tiêu đề*

## Thực hành trên mã nguồn

Tệp [AndroidManifest.xml](../tu-dien/README.md#androidmanifestxml) khai báo gói. Tệp strings.xml chứa chuỗi, overlays.xml chỉ ra giá trị thay thế. Chúng dùng [XML](../tu-dien/README.md#xml) (Extensible Markup Language), định dạng văn bản có thẻ. `rro.go` là mã của công cụ build [Soong](../tu-dien/README.md#soong) xử lý RRO.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
sample=docs/lab-02-mybrand/mau
cat "$sample/PlatformInfo/res/values/strings.xml"
cat "$sample/Theme/AndroidManifest.xml" "$sample/Theme/res/xml/overlays.xml"
rg -n 'rroPartition|ProductPath|InstallFile' build/soong/java/rro.go
```

**Đọc kết quả.** Ghép [targetPackage](../tu-dien/README.md#targetpackage) với tên gói ứng dụng, [targetName](../tu-dien/README.md#targetname) với Dashboard (nhóm tài nguyên được phép thay, gọi là [overlayable](../tu-dien/README.md#overlayable)) và `target` với `string/dashboard_title`. [resourcesMap](../tu-dien/README.md#resourcesmap) trỏ đến tệp ánh xạ. [policy](../tu-dien/README.md#policy) product cho phép RRO đặt trên [partition](../tu-dien/README.md#partition) product. Theme không chứa mã thực thi. Kiểm tra [hướng dẫn RRO](https://source.android.com/docs/core/runtime/rros) khi thêm loại tài nguyên mới.

`am get-current-user` hỏi mã người đang dùng Android. `cmd overlay enable` bật gói, `lookup` tra giá trị thực tế và `disable` tắt gói.

[![Từ một resource đến tiêu đề đã đổi](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Từ một resource đến tiêu đề đã đổi*

So sánh kết quả lookup trước và sau bước bật overlay. Giữ nguyên user trong suốt thí nghiệm.

## Thử trên VM MyBrand

Dùng [VM](../tu-dien/README.md#vm) (Virtual Machine) của sản phẩm mẫu [MyBrand](../tu-dien/README.md#mybrand). Lưu trạng thái ban đầu. Nếu overlay đã bật, ghi lại để khôi phục sau. Dùng user đang hiển thị [UI](../tu-dien/README.md#ui) (User Interface) thay cho giả định user 0.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
user_id=$(adb shell am get-current-user | tr -d '\r')
pkg=com.mybrand.platforminfo
overlay=com.mybrand.platforminfo.theme
adb shell cmd overlay list --user "$user_id" "$pkg"
adb shell cmd overlay lookup --user "$user_id" "$pkg" "$pkg:string/dashboard_title"
```

Khi overlay có trong danh sách, bật rồi kiểm tra cả giá trị và giao diện. -S khởi động lại riêng app lab để đọc lại chuỗi.

```bash
adb shell cmd overlay enable --user "$user_id" "$overlay"
adb shell cmd overlay lookup --user "$user_id" "$pkg" "$pkg:string/dashboard_title"
adb shell am start -S --user "$user_id" -n "$pkg/.MainActivity"
```

Nếu ban đầu tắt, hoàn nguyên và xác nhận chuỗi gốc.

```bash
adb shell cmd overlay disable --user "$user_id" "$overlay"
adb shell cmd overlay lookup --user "$user_id" "$pkg" "$pkg:string/dashboard_title"
adb shell am start -S --user "$user_id" -n "$pkg/.MainActivity"
```

**Chẩn đoán.** Nếu thiếu overlay, xét đóng gói và user. Nếu có nhưng không áp dụng, xem `adb shell cmd overlay dump "$overlay"` và [log](../tu-dien/README.md#log) của idmap. Đối chiếu nhóm, partition, resource và cấu hình đang thắng.

**Tự kiểm.** Nếu đổi cách tính uptime, phải sửa mã. Khi gọi API hạn chế, kiểm tra [SDK](../tu-dien/README.md#sdk) (Software Development Kit), quyền lúc chạy và chính sách. Thư mục [priv-app](../tu-dien/README.md#priv-app), [allowlist](../tu-dien/README.md#allowlist) theo partition, chữ ký và chú thích `@SystemApi` có vai trò riêng. Trên r2, nếu thiết bị cung cấp [INFO_MAKE](../tu-dien/README.md#info_make), quyền đọc là [CAR_INFO](../tu-dien/README.md#car_info) loại thông thường (`normal`).

---

**Mở mã nguồn** · [rro.go](../../build/soong/java/rro.go) · [OverlayManagerShellCommand.java](../../frameworks/base/services/core/java/com/android/server/om/OverlayManagerShellCommand.java)

[← Đóng gói Dashboard vào product.img](../lab-03-platform-info/README.md) · [Mục lục](../README.md) · [Bring-up thiết bị vật lý theo từng mốc →](../15-bring-up/README.md)
