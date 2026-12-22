# 16 · Đọc SELinux denial và kiểm tra nhãn

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 24](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=24) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=21)

[SELinux](../tu-dien/README.md#selinux) (Security-Enhanced Linux) là cơ chế [MAC](../tu-dien/README.md#mac) (Mandatory Access Control) của Linux. Một [denial](../tu-dien/README.md#denial) là thông báo từ chối thao tác. Khi gặp lỗi truy cập, hãy phân biệt ba lớp kiểm tra.

1. [framework](../tu-dien/README.md#framework) có thể kiểm tra permission trước khi gửi yêu cầu tới [kernel](../tu-dien/README.md#kernel).
2. [DAC](../tu-dien/README.md#dac) (Discretionary Access Control) xét danh tính và quyền theo chủ sở hữu, nhóm, chế độ truy cập tệp.
3. SELinux dùng [policy](../tu-dien/README.md#policy) để xét [domain](../tu-dien/README.md#domain), [type](../tu-dien/README.md#type) của đối tượng đích, lớp đối tượng và thao tác. [root](../tu-dien/README.md#root) cũng chịu kiểm soát này.

[AVC](../tu-dien/README.md#avc) (Access Vector Cache) lưu các quyết định kiểm tra quyền để SELinux có thể dùng lại. Trong dòng [log](../tu-dien/README.md#log) `avc: denied`, `scontext` là [context](../tu-dien/README.md#context) của bên yêu cầu, `tcontext` là nhãn đích, `tclass` là lớp đối tượng.

```text
avc: denied { read } scontext=u:r:mybrand_diag:s0 tcontext=u:object_r:mybrand_status_file:s0 tclass=file
```

Đây là tình huống giả lập từ sách. Chủ thể mybrand_diag muốn đọc (`read`) một tệp (`file`) có kiểu mybrand_status_file. Cần kiểm tra đường dẫn, nhãn đúng theo thiết kế, thao tác dự kiến và [API](../tu-dien/README.md#api) (Application Programming Interface) thay thế trước khi nghĩ đến quy tắc mới. Không suy ra quyền ghi hoặc toàn quyền thư mục từ một denial đọc.

[![Giải mã một dòng avc: denied](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Giải mã một dòng avc: denied*

## Thực hành trên mã nguồn

`service_contexts` ánh xạ tên dịch vụ sang nhãn. `property_contexts` làm tương tự với thuộc tính hệ thống. Các tệp .te chứa quy tắc theo kiểu bảo mật. [Binder](../tu-dien/README.md#binder) chuyển lời gọi giữa các process.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'IVehicle/default' system/sepolicy/private/service_contexts
rg -n 'hal_attribute_service|binder_call' system/sepolicy/private/hal_vehicle.te
rg -n 'hal_server_domain|init_daemon_domain' system/sepolicy/vendor/hal_vehicle_default.te
rg -n 'vhal_proxy_server_port' device/google/cuttlefish/shared/sepolicy/vendor/property_contexts
cat device/google/cuttlefish/shared/auto/sepolicy/vendor/hal_vehicle_default.te
```

**Đọc kết quả.** Phân biệt kiểu của dịch vụ `hal_vehicle_service`, miền của process `hal_vehicle_default` và kiểu của thuộc tính `vendor_vhal_proxy_server_port_prop`. Quyền tìm dịch vụ, transaction Binder và đọc cổng kết nối [backend](../tu-dien/README.md#backend) là các thao tác khác nhau.

Trong hình, `file_contexts` quy định nhãn dự kiến theo đường dẫn. Chế độ [enforcing](../tu-dien/README.md#enforcing) nghĩa là SELinux thực sự chặn thao tác bị chính sách cấm.

[![Điều tra lỗi truy cập khi SELinux enforcing](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Điều tra lỗi truy cập khi SELinux enforcing*

Rẽ phải khi thiếu bằng chứng. Kiểm tra nhãn và nhu cầu truy cập trước khi đánh giá quy tắc cấp quyền.

## Khi có VM

`-Z` yêu cầu in nhãn bảo mật. [logcat](../tu-dien/README.md#logcat) in log Android để tìm các thông báo từ chối.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell getenforce
adb shell ps -AZ | grep -i vehicle
adb shell ls -Z /apex/com.android.hardware.automotive.vehicle/bin/hw
adb logcat -b all -d | grep -F 'avc: denied' | tail -10
```

**Tự kiểm.** Đối chiếu thời gian và process của lỗi với AVC. Không có dòng phù hợp có thể do log bị giới hạn hoặc xoay vòng. Ngoại lệ bảo mật [SecurityException](../tu-dien/README.md#securityexception) của API cũng có thể xảy ra hoàn toàn ở framework. Giữ enforcing, không sao chép quy tắc sinh tự động hoặc bỏ [neverallow](../tu-dien/README.md#neverallow), ràng buộc cấm cấp một số quyền khi biên dịch chính sách.

---

**Mở mã nguồn** · [hal_vehicle.te](../../system/sepolicy/private/hal_vehicle.te) · [hal_vehicle_default.te](../../device/google/cuttlefish/shared/auto/sepolicy/vendor/hal_vehicle_default.te)

[← Bring-up thiết bị vật lý theo từng mốc](../15-bring-up/README.md) · [Mục lục](../README.md) · [Điều tra lỗi build, boot và runtime →](../17-debug/README.md)
