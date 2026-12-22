# 08 · Binder IPC và AIDL

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 12](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=12) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=9)

[IPC](../tu-dien/README.md#ipc) (Inter-Process Communication) cho phép hai process trao đổi dữ liệu dù chúng có bộ nhớ riêng. [Binder](../tu-dien/README.md#binder) đưa yêu cầu từ process gọi sang process xử lý. [AIDL](../tu-dien/README.md#aidl) (Android Interface Definition Language) là ngôn ngữ mô tả các hàm được phép gọi để công cụ sinh mã kết nối hai bên.

1. Ứng dụng gọi [bindService](../tu-dien/README.md#bindservice) để kết nối với một [Service](../tu-dien/README.md#service). Khi kết nối thành công, đối tượng [ServiceConnection](../tu-dien/README.md#serviceconnection) nhận [IBinder](../tu-dien/README.md#ibinder), tham chiếu dùng để gửi [transaction](../tu-dien/README.md#transaction). Mỗi transaction chuyển một yêu cầu qua Binder.
2. [Stub](../tu-dien/README.md#stub) do AIDL sinh ra để nhận transaction và chuyển yêu cầu tới hàm xử lý. `Stub.asInterface` trả về đối tượng cục bộ nếu phù hợp. Nếu dịch vụ ở process khác, [client](../tu-dien/README.md#client) nhận một [Proxy](../tu-dien/README.md#proxy).
3. Proxy ghi tham số vào [Parcel](../tu-dien/README.md#parcel), vùng dữ liệu dùng cho transaction. Binder chuyển nó sang [server](../tu-dien/README.md#server). Stub giải mã rồi gọi [implementation](../tu-dien/README.md#implementation).

Với dịch vụ hệ thống đăng ký theo tên, [Service Manager](../tu-dien/README.md#service-manager) giúp tìm tham chiếu Binder. Trong ví dụ, [Activity](../tu-dien/README.md#activity) quản lý màn hình, còn [ProbeService](../tu-dien/README.md#probeservice) là dịch vụ chạy ở process riêng có hậu tố `:probe`.

Hình dùng [MainActivity](../tu-dien/README.md#mainactivity) để chỉ màn hình phía gọi. [IProbe](../tu-dien/README.md#iprobe) là giao diện mẫu. `IProbe.Stub` nhận yêu cầu. [PID](../tu-dien/README.md#pid) (Process Identifier) nhận diện process, còn [UID](../tu-dien/README.md#uid) (User Identifier) cho biết danh tính Linux để xét quyền.

Hàm trả số nguyên (`int`) trong mẫu là đồng bộ. [worker](../tu-dien/README.md#worker) của client có thể phải chờ [thread](../tu-dien/README.md#thread) bên server. Tránh giữ khóa khi gọi ra ngoài vì bên kia có thể thực hiện [callback](../tu-dien/README.md#callback), tức gọi lại vào mã của bạn. Với [oneway](../tu-dien/README.md#oneway), lời gọi từ xa không đợi bên nhận thực thi xong, nhưng hàng đợi vẫn có thể quá tải. Server cần kiểm quyền trước khi chuyển danh tính hoặc chuyển việc sang thread khác.

[![Hai process trong cùng một ứng dụng](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Hai process trong cùng một ứng dụng*

## Thực hành trên mã nguồn

Hàm `serverPid` trả PID của bên xử lý. Sinh mã thật từ [IProbe.aidl](../lab-02-mybrand/mau/PlatformInfo/src/com/mybrand/platforminfo/IProbe.aidl). Biến `gen` trỏ vào thư mục tạm để bạn đọc tiếp.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
src=docs/lab-02-mybrand/mau/PlatformInfo/src
gen=$(mktemp -d)
prebuilts/build-tools/linux-x86/bin/aidl --lang=java -I"$src" -o"$gen" "$src/com/mybrand/platforminfo/IProbe.aidl"
rg -n 'queryLocalInterface|Proxy\(|onTransact|transact\(|readInt|writeInt' "$gen/com/mybrand/platforminfo/IProbe.java"
rg -n 'getCallingPid|oneway transactions' frameworks/base/core/java/android/os/Binder.java
```

**Đọc kết quả.** Tìm cặp `writeInt` và `readInt` để xem nơi ghi và đọc giá trị trả về. So sánh với [ProbeService](../lab-02-mybrand/mau/PlatformInfo/src/com/mybrand/platforminfo/ProbeService.java). PID của [caller](../tu-dien/README.md#caller) chỉ hữu ích để quan sát, đặc biệt oneway có thể không cung cấp PID.

Trong mã sinh ra, `Stub.Proxy` đại diện phía gọi và `onTransact` nhận transaction phía dịch vụ. Tìm nhãn `MyBrandProbe` trong [log](../tu-dien/README.md#log) để so PID.

[![Theo dấu giá trị trả về của serverPid()](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Theo dấu giá trị trả về của serverPid()*

Chú ý bước 2 và 5 đi qua biên process. Tìm chỗ ghi và đọc số nguyên trong mã Java vừa sinh.

## Khi có MyBrand từ Lab 3

[am](../tu-dien/README.md#am) mở màn hình, [logcat](../tu-dien/README.md#logcat) đọc log, [ps](../tu-dien/README.md#ps) liệt kê process. `MyBrandProbe` là nhãn log của ứng dụng mẫu.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell am start --user current -n com.mybrand.platforminfo/.MainActivity
adb logcat -d -s MyBrandProbe:I
adb shell ps -A | grep com.mybrand.platforminfo
```

**Tự kiểm.** Ghép hai dòng log gần nhất. PID caller phải bằng PID client trong transaction này. PID server khác vì `android:process=":probe"`. Hai process vẫn có thể cùng UID. Thử dự đoán điều gì thay đổi nếu bỏ thuộc tính process. Khi chạy cùng process, Stub có thể được gọi trực tiếp ngay trên thread của client.

---

**Mở mã nguồn** · [Binder.java](../../frameworks/base/core/java/android/os/Binder.java) · [BpBinder.cpp](../../frameworks/native/libs/binder/BpBinder.cpp)

[← Partition, image và mount point](../07-partition-image/README.md) · [Mục lục](../README.md) · [HAL và Stable AIDL →](../09-hal-stable-aidl/README.md)
