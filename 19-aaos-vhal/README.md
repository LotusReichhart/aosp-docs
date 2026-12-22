# 19 · AAOS và một lần đọc INFO_MAKE

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 27](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=27) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=24)

[AAOS](../tu-dien/README.md#aaos) (Android Automotive OS) là Android chạy trên máy tính của xe. [Android Auto](../tu-dien/README.md#android-auto) trình chiếu trải nghiệm từ điện thoại. Trong bài này, ta dùng VM [Cuttlefish](../tu-dien/README.md#cuttlefish) để đọc dữ liệu xe mô phỏng.

- [Build.MODEL](../tu-dien/README.md#buildmodel) cho biết tên mẫu thiết bị Android, ví dụ MyBrand AAOS Lab.
- [INFO_MAKE](../tu-dien/README.md#info_make) là thuộc tính chỉ thương hiệu nhà sản xuất xe. Lớp giao tiếp phần cứng xe [VHAL](../tu-dien/README.md#vhal) (Vehicle Hardware Abstraction Layer) cung cấp giá trị này. [areaId](../tu-dien/README.md#areaid) là mã vùng áp dụng, bằng 0 cho thông tin chung toàn xe.

**Đọc hình.** Tên mẫu máy do [product](../tu-dien/README.md#product) đặt. Toy Vehicle là giá trị kiểu String minh họa trên [Dashboard](../tu-dien/README.md#dashboard). [CAR_INFO](../tu-dien/README.md#car_info) là quyền đọc thông tin xe. Giá trị thực tế do [backend](../tu-dien/README.md#backend) mô phỏng cung cấp.

**Đọc sơ đồ chữ.** [Car API](../tu-dien/README.md#car-api) cung cấp các hàm lập trình cho ứng dụng xe. [Binder](../tu-dien/README.md#binder) chuyển lời gọi giữa các process Android. [gRPC](../tu-dien/README.md#grpc) dùng [RPC](../tu-dien/README.md#rpc) (Remote Procedure Call) để gửi yêu cầu giữa [guest](../tu-dien/README.md#guest) và [host](../tu-dien/README.md#host).

| Nơi chạy | Đọc từ trái sang phải |
|---|---|
| Ứng dụng | [MainActivity](../tu-dien/README.md#mainactivity) là màn hình chính. [CarPropertyManager](../tu-dien/README.md#carpropertymanager) là lớp dùng để hỏi thông tin xe. |
| Dịch vụ xe [CarService](../tu-dien/README.md#carservice) | [ICarProperty](../tu-dien/README.md#icarproperty) là giao diện Binder. [CarPropertyService](../tu-dien/README.md#carpropertyservice) tiếp nhận yêu cầu và kiểm quyền. |
| Bên trong dịch vụ | [PropertyHalService](../tu-dien/README.md#propertyhalservice) chuyển đổi dữ liệu. [VehicleHal](../tu-dien/README.md#vehiclehal) điều phối yêu cầu. [AidlVehicleStub](../tu-dien/README.md#aidlvehiclestub) gọi giao diện xe được mô tả bằng [AIDL](../tu-dien/README.md#aidl) (Android Interface Definition Language), ngôn ngữ khai báo giao diện. |
| VM | [IVehicle](../tu-dien/README.md#ivehicle) là giao diện xe. [getValues](../tu-dien/README.md#getvalues) yêu cầu nhiều giá trị. [DefaultVehicleHal](../tu-dien/README.md#defaultvehiclehal) triển khai giao diện, [GRPCVehicleHardware](../tu-dien/README.md#grpcvehiclehardware) chuyển tiếp qua gRPC. |
| Host | Proxy gửi yêu cầu tới [FakeVehicleHardware](../tu-dien/README.md#fakevehiclehardware), phần mô phỏng thiết bị xe. |

[![Màn hình đang hiển thị tên thiết bị hay hãng xe?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Màn hình đang hiển thị tên thiết bị hay hãng xe?*

```text
MainActivity → CarPropertyManager
    → ICarProperty qua Binder → CarPropertyService
    → PropertyHalService → VehicleHal → AidlVehicleStub
    → IVehicle.getValues qua Binder → DefaultVehicleHal
    → GRPCVehicleHardware của guest → proxy trên host → FakeVehicleHardware
```

## Thực hành trên mã nguồn

Trong mã, [ID](../tu-dien/README.md#id) (Identifier) là mã định danh. Kiểu `String` chỉ chuỗi ký tự, `global` áp dụng toàn xe, `read-only` chỉ cho đọc và `static` cho biết giá trị không đổi trong khi hệ thống chạy. CAR_INFO là quyền đọc một số thông tin xe.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
car=packages/services/Car
lib=$car/car-lib/src/android/car
srv=$car/service/src/com/android/car
rg -n -B15 'int INFO_MAKE =' "$lib/VehiclePropertyIds.java"
rg -n 'mService.getProperty\(|getProperty\(int' "$lib/hardware/property/"{ICarProperty.aidl,CarPropertyManager.java}
rg -n 'mPropertyHalService.getProperty\(|mVehicleHal.get\(|mVehicleStub.get\(\).get\(|iVehicle.getValues\(' "$srv/"{CarPropertyService,AidlVehicleStub,hal/PropertyHalService,hal/VehicleHal}.java
cf=device/google/cuttlefish
rg -n 'GRPCVehicleHardware|waitForConnected|kServiceName' "$cf/guest/hals/vehicle/VehicleService.cpp"
rg -n 'FakeVehicleHardware|GrpcVehicleProxyServer' "$cf/host/commands/vhal_proxy_server/vhal_proxy_server.cpp"
rg -n -A4 '::INFO_MAKE' hardware/interfaces/automotive/vehicle/aidl/impl/current/default_config/config/DefaultProperties.json
```

**Đọc kết quả.** INFO_MAKE mang ID 286261505, kiểu String, global nên areaId 0, read-only và static. Quyền đọc là CAR_INFO. Cấu hình tham khảo ghi Toy Vehicle. Cần kiểm tra cấu hình được nạp và giá trị thực trước khi khẳng định kết quả. Nếu gRPC chưa kết nối, dịch vụ có thể thoát trước khi đăng ký. Phương thức đồng bộ của app có thể đợi [callback](../tu-dien/README.md#callback) bên dưới nên [mẫu](../lab-02-mybrand/mau/PlatformInfo/src/com/mybrand/platforminfo/MainActivity.java) đọc trên [worker](../tu-dien/README.md#worker).

`getProperty` hỏi một thuộc tính. `onGetValues` nhận phản hồi qua callback. [CarPropertyValue](../tu-dien/README.md#carpropertyvalue) là đối tượng chứa giá trị và trạng thái trả về ứng dụng.

[![Đọc INFO_MAKE từ ứng dụng tới host](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Đọc INFO_MAKE từ ứng dụng tới host*

Đường liền đưa yêu cầu từ app đến host. Đường đứt đưa kết quả về. Hãy chỉ ra hai lần chuyển qua Binder và một lần qua gRPC trên chiều đi.

## Khi có VM

`pm list features` liệt kê tính năng, `service check` tra tên dịch vụ và [dumpsys](../tu-dien/README.md#dumpsys) in thông tin chẩn đoán.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell pm list features | grep automotive
adb shell service check car_service
adb shell service check android.hardware.automotive.vehicle.IVehicle/default
adb shell dumpsys car_service | grep -iE 'INFO_MAKE|286261505' | head
```

Sau Lab 3, mở Dashboard và ghi giá trị. dumpsys không nhất thiết in từng property. Khi không thấy cấu hình, kiểm tra khả năng hỗ trợ và quyền. Khi nhận lỗi `unavailable` (chưa có dữ liệu), phân biệt thời điểm CarService sẵn sàng với thời điểm có giá trị. Nếu `disconnected` (mất kết nối), bỏ kết quả cũ và kết nối lại theo [lifecycle](../tu-dien/README.md#lifecycle).

**Bài nộp.** Đánh dấu hai biên Binder và một biên gRPC trên sơ đồ, thêm bằng chứng từng biên. Phân biệt suy luận từ source với lời gọi đã quan sát. Không dùng dữ liệu mô phỏng để kết luận về xe thật.

---

**Mở mã nguồn** · [VehiclePropertyIds.java](../../packages/services/Car/car-lib/src/android/car/VehiclePropertyIds.java) · [CarPropertyService.java](../../packages/services/Car/service/src/com/android/car/CarPropertyService.java) · [vhal_proxy_server.cpp](../../device/google/cuttlefish/host/commands/vhal_proxy_server/vhal_proxy_server.cpp)

[← AVB, OTA, Virtual A/B và Mainline](../18-avb-ota-apex/README.md) · [Mục lục](../README.md) · [Kiểm thử, quản lý source và technical review →](../20-testing-review/README.md)
