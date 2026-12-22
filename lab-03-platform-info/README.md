# Lab 3 · Đóng gói Dashboard vào product.img

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 21](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=21) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=18)

**Đích đến.** Đưa [Dashboard](../tu-dien/README.md#dashboard), màn hình tổng hợp thông tin của ứng dụng, vào `product.img`, [image](../tu-dien/README.md#image) chứa toàn bộ nội dung mà bản Android này sẽ cài vào `product`. Chứng minh [IPC](../tu-dien/README.md#ipc) (Inter-Process Communication) hoạt động. Một [Service](../tu-dien/README.md#service) chạy ở [process](../tu-dien/README.md#process) riêng. Ứng dụng cũng đọc [INFO_MAKE](../tu-dien/README.md#info_make), thuộc tính cho biết thương hiệu xe.

Ba tệp cần đọc lần lượt mô tả [module](../tu-dien/README.md#module), [manifest](../tu-dien/README.md#manifest) của ứng dụng và [Activity](../tu-dien/README.md#activity). Xem [module](../lab-02-mybrand/mau/PlatformInfo/Android.bp.in), [manifest](../lab-02-mybrand/mau/PlatformInfo/AndroidManifest.xml) và [Activity](../lab-02-mybrand/mau/PlatformInfo/src/com/mybrand/platforminfo/MainActivity.java).

**Đọc hình.** Trên [AAOS](../tu-dien/README.md#aaos) (Android Automotive OS), hệ điều hành Android cho xe, MyBrand là tên sản phẩm mẫu. MainActivity là [client](../tu-dien/README.md#client), ProbeService là [server](../tu-dien/README.md#server). [Binder](../tu-dien/README.md#binder) chuyển lời gọi. Mỗi bên có [PID](../tu-dien/README.md#pid) (Process Identifier) riêng. [worker](../tu-dien/README.md#worker) gọi [Car API](../tu-dien/README.md#car-api), [API](../tu-dien/README.md#api) (Application Programming Interface) dành cho xe. MyBrandProbe là nhãn [log](../tu-dien/README.md#log) của hai bên. Uptime là thời gian hoạt động từ lúc máy khởi động, trừ lúc ngủ sâu trong ví dụ này.

[![Đọc từng dòng trên Dashboard](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Đọc từng dòng trên Dashboard*

## Thực hành trên mã nguồn

`sdk_version` chọn phiên bản [SDK](../tu-dien/README.md#sdk) (Software Development Kit). [product_specific](../tu-dien/README.md#product_specific) chọn đích cài đặt. `uses-feature` khai báo tính năng, `uses-permission` yêu cầu quyền, `exported` điều khiển khả năng thành phần được gọi từ bên ngoài. [bindService](../tu-dien/README.md#bindservice) yêu cầu kết nối dịch vụ.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
app=docs/lab-02-mybrand/mau/PlatformInfo
rg -n 'name:|sdk_version|libs:|product_specific' "$app/Android.bp.in"
rg -n 'uses-feature|uses-permission|exported|process=' "$app/AndroidManifest.xml"
rg -n 'bindService|createCar|readMake|getProperty\(|disconnect' "$app/src"
```

**Đọc kết quả.** Thư viện [android.car-stubs](../tu-dien/README.md#androidcar-stubs) cung cấp khai báo API lúc biên dịch. Khi chạy, Android cung cấp các lớp qua danh sách [boot class path](../tu-dien/README.md#boot-class-path). Xem [car_system.mk](../../packages/services/Car/car_product/build/car_system.mk) và tìm `PRODUCT_BOOT_JARS` cùng `PRODUCT_APEX_BOOT_JARS`, hai danh sách gói lớp Java trực tiếp và qua gói hệ thống [APEX](../tu-dien/README.md#apex) (Android Pony EXpress). Mẫu khai báo tính năng automotive vì chỉ dành cho xe. Activity mở được bằng thông điệp [Intent](../tu-dien/README.md#intent), còn dịch vụ chỉ dùng nội bộ. Ứng dụng không cần [platform key](../tu-dien/README.md#platform-key) hay thư mục [priv-app](../tu-dien/README.md#priv-app). Hàm [uptimeMillis](../tu-dien/README.md#uptimemillis) trả thời gian hoạt động tính bằng mili giây khi tạo Activity.

`mybrand_auto` là tên sản phẩm, `MyBrandPlatformInfo` là tên module. [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) kết nối máy tính với Android. `adb install` cài ứng dụng trực tiếp. Trong hình, `android_app` khai báo cách tạo gói ứng dụng [APK](../tu-dien/README.md#apk) (Android Package). [PRODUCT_PACKAGES](../tu-dien/README.md#product_packages) liệt kê module có trong [product](../tu-dien/README.md#product). Trên [guest](../tu-dien/README.md#guest), `pm path` hỏi đường dẫn gói đã cài.

[![Đưa PlatformInfo vào product.img](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Đưa PlatformInfo vào product.img*

Trước khi boot, đối chiếu cả khai báo module và cấu hình product. Sau khi boot, kiểm tra lại đường dẫn APK.

## Build trong phiên lệnh MyBrand từ Lab 2

[get_build_var](../tu-dien/README.md#get_build_var) hỏi cấu hình. [TARGET_PRODUCT](../tu-dien/README.md#target_product) cho biết tên sản phẩm đã chọn, [m](../tu-dien/README.md#m-build) yêu cầu build, [ANDROID_PRODUCT_OUT](../tu-dien/README.md#android_product_out) trỏ tới thư mục kết quả. `MyBrandThemeOverlay` là gói đổi tiêu đề ở Lab 4.

```bash
get_build_var TARGET_PRODUCT
m -j2 MyBrandPlatformInfo MyBrandThemeOverlay
find "$ANDROID_PRODUCT_OUT/product" -iname '*mybrand*.apk'
```

Xác nhận [target](../tu-dien/README.md#target) là mybrand_auto và bước module thành công trước khi build lại bộ image. Khi đổi APK, nếu chỉ chạy `m productimage` để tạo lại `product.img`, bạn có thể vẫn đang dùng `super.img` hoặc [metadata](../tu-dien/README.md#metadata) xác minh của bản cũ. Hãy kiểm tra cả [super](../tu-dien/README.md#super) và `vbmeta` trước khi chạy VM. Khi build thành công, khởi chạy theo Lab 1 trong đúng phiên MyBrand trên [host](../tu-dien/README.md#host) đang rảnh, với VM thực hành tương ứng.

```bash
m -j2
```

## Khi đã boot MyBrand

[getprop](../tu-dien/README.md#getprop) đọc thuộc tính, trong đó [fingerprint](../tu-dien/README.md#fingerprint) nhận diện bản build. `am start -W` mở màn hình và đợi kết quả. [logcat](../tu-dien/README.md#logcat) lọc log theo nhãn MyBrandProbe.

Phần sau `adb shell` chạy trên Android.

```bash
adb shell getprop ro.product.model
adb shell getprop ro.build.fingerprint
adb shell pm path --user current com.mybrand.platforminfo
adb shell am start -W --user current -n com.mybrand.platforminfo/.MainActivity
adb logcat -d -s MyBrandProbe:I
```

**Đạt** khi APK ở /product/app, model MyBrand AAOS Lab, Activity hiển thị phiên bản, API, uptime và hai PID khác nhau. Ghi riêng giá trị INFO_MAKE hoặc lý do không đọc được. Nếu đường dẫn ở /data/app, kiểm tra bản cập nhật đang che gói gốc. Nếu shell thấy ứng dụng nhưng [Launcher](../tu-dien/README.md#launcher) không thấy, kiểm tra người dùng, Intent, trạng thái gói và giới hạn [UI](../tu-dien/README.md#ui) (User Interface) của AAOS. Chỉ dùng [VM](../tu-dien/README.md#vm) (Virtual Machine) mô phỏng xe đứng yên.

---

**Mở mã nguồn** · [Android.bp](../../packages/services/Car/car-lib/Android.bp)

[← Tạo product MyBrand kế thừa Cuttlefish](../lab-02-mybrand/README.md) · [Mục lục](../README.md) · [RRO, quyền đặc biệt và System API →](../lab-04-rro/README.md)
