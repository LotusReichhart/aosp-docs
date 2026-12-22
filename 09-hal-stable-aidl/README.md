# 09 · HAL và Stable AIDL

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 13](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=13) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=10)

[HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer) là lớp giúp [framework](../tu-dien/README.md#framework) sử dụng phần cứng qua một giao diện chung, dù [implementation](../tu-dien/README.md#implementation) khác nhau. [AIDL](../tu-dien/README.md#aidl) (Android Interface Definition Language) mô tả giao diện. [Stable AIDL](../tu-dien/README.md#stable-aidl) thêm quy tắc quản lý phiên bản để bên gọi và bên cung cấp có thể cập nhật độc lập.

Ví dụ, [IVehicle](../tu-dien/README.md#ivehicle) là giao diện của [VHAL](../tu-dien/README.md#vhal) (Vehicle Hardware Abstraction Layer). Hàm [getValues](../tu-dien/README.md#getvalues) nhận một lô yêu cầu và một [callback](../tu-dien/README.md#callback), tức cách gọi lại khi có kết quả. Dùng [requestId](../tu-dien/README.md#requestid) (mã yêu cầu) để ghép từng kết quả và xử lý [timeout](../tu-dien/README.md#timeout) (quá thời hạn chờ).

Khi giao tiếp giữa [system](../tu-dien/README.md#system) và [vendor](../tu-dien/README.md#vendor), cơ chế [VINTF](../tu-dien/README.md#vintf) (Vendor Interface) mô tả yêu cầu tương thích. Chú thích [@VintfStability](../tu-dien/README.md#vintfstability) và thuộc tính `stability` của [aidl_interface](../tu-dien/README.md#aidl_interface), module khai báo AIDL, đánh dấu phạm vi ổn định. Hệ build lưu [snapshot](../tu-dien/README.md#snapshot) của [API](../tu-dien/README.md#api) (Application Programming Interface) đã [freeze](../tu-dien/README.md#freeze), tức đã chốt phiên bản để kiểm tra tương thích.

Trong hình, [CarService](../tu-dien/README.md#carservice) là dịch vụ Android xử lý yêu cầu về xe. Phía C++ dùng [backend](../tu-dien/README.md#backend) [NDK](../tu-dien/README.md#ndk) (Native Development Kit) và thư viện [libbinder_ndk](../tu-dien/README.md#libbinder_ndk) để chuyển lời gọi qua [Binder](../tu-dien/README.md#binder), cơ chế giao tiếp giữa process. Xem thêm [hướng dẫn HAL AIDL](https://source.android.com/docs/core/architecture/aidl/aidl-hals).

Một dịch vụ đầy đủ còn cần [binary](../tu-dien/README.md#binary), [init](../tu-dien/README.md#init), [manifest](../tu-dien/README.md#manifest), [policy](../tu-dien/README.md#policy) và [product](../tu-dien/README.md#product).

[![Một giao diện, hai phía triển khai](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Một giao diện, hai phía triển khai*

## Thực hành trên mã nguồn

`diff -u` so sánh hai bản khai báo. `kServiceName` là tên dịch vụ, `waitForConnected` đợi kết nối còn [AServiceManager_addService](../tu-dien/README.md#aservicemanager_addservice) đăng ký dịch vụ để bên khác tìm thấy.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
v=hardware/interfaces/automotive/vehicle/aidl
api=android/hardware/automotive/vehicle
rg -n 'VintfStability|interface IVehicle|getValues\(' "$v/$api/IVehicle.aidl"
rg -n 'stability|frozen|version:|backend|cpp:' "$v/Android.bp"
ls "$v/aidl_api/android.hardware.automotive.vehicle"
diff -u "$v/aidl_api/android.hardware.automotive.vehicle/"{3,4}"/$api/IVehicle.aidl" | head -60
rg -n 'kServiceName|waitForConnected|AServiceManager_addService' device/google/cuttlefish/guest/hals/vehicle/VehicleService.cpp
```

**Đọc kết quả.** Cây có bản API 4 nhưng VM [CF](../tu-dien/README.md#cf) (Cuttlefish) có [fragment](../tu-dien/README.md#fragment) ghi 3. Mỗi [instance](../tu-dien/README.md#instance) có phiên bản cần đối chiếu với thư viện được liên kết, phiên bản do mã thực thi báo và bài kiểm tra VINTF. Không sửa bản đã chốt chỉ để vượt kiểm thử.

Mỗi [property](../tu-dien/README.md#property) có thể trả về qua hàm `onGetValues`. Đây là đường trả dữ liệu trong hình.

[![getValues trả dữ liệu qua callback](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · getValues trả dữ liệu qua callback*

Ở đường về, dùng requestId để nối từng kết quả với yêu cầu ban đầu.

## Khi có VM

`service check` hỏi xem dịch vụ có được tìm thấy. [getprop](../tu-dien/README.md#getprop) đọc trạng thái do init, process đầu tiên Android, quản lý. `vsock` là kênh liên lạc giữa VM và host, `eth` chỉ kết nối mạng Ethernet.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell service check android.hardware.automotive.vehicle.IVehicle/default
adb shell getprop init.svc.vendor.vehicle-cf-vsock
adb shell getprop init.svc.vendor.vehicle-cf-eth
```

**Bài thiết kế.** Với [IHealth](../tu-dien/README.md#ihealth), giao diện giả định trong sách, thử thêm trường trạng thái có giá trị mặc định vào cuối [parcelable](../tu-dien/README.md#parcelable), kiểu dữ liệu có thể chuyển qua Binder. Mô tả cách client cũ bỏ qua trường và client mới xử lý dữ liệu cũ. Liệt kê phần còn thiếu để chạy được, gồm binary, luồng Binder, tên đăng ký, cấu hình init, VINTF manifest (manifest), chính sách bảo mật [SELinux](../tu-dien/README.md#selinux) (Security-Enhanced Linux), product và kiểm thử. Phân biệt cập nhật API đang phát triển với freeze để phát hành.

---

**Mở mã nguồn** · [IVehicle.aidl](../../hardware/interfaces/automotive/vehicle/aidl/android/hardware/automotive/vehicle/IVehicle.aidl) · [Android.bp](../../hardware/interfaces/automotive/vehicle/aidl/Android.bp)

[← Binder IPC và AIDL](../08-binder-aidl/README.md) · [Mục lục](../README.md) · [VINTF, manifest và compatibility matrix →](../10-vintf/README.md)
