# Từ điển AOSP và Android Automotive

[Mục lục giáo trình](../README.md) · [Tra câu lệnh và ký hiệu](lenh.md) · [Bài nhập môn](../00-nhap-mon/README.md)

**393 mục từ.** Tìm theo tên bạn gặp trong mã nguồn hoặc nhật ký bằng Ctrl+F. Các từ viết tắt có tên đầy đủ bằng tiếng Anh. Phần giải thích cho biết bạn gặp thuật ngữ đó ở đâu và nó có vai trò gì trong Android.

**Theo dõi một ứng dụng qua ba giai đoạn**

1. Khi bạn [build](#build) ứng dụng, [Soong](#soong) đọc [Android.bp](#androidbp) để tạo [APK](#apk). Khi build cả Android, hệ thống có thể đưa APK vào một [image](#image) như `product.img`.
2. Khi khởi động, Android [mount](#mount) [filesystem](#filesystem) của [partition](#partition) `product` để các chương trình có thể đọc file qua đường dẫn `/product`.
3. Khi bạn mở ứng dụng, Android chạy mã trong một [process](#process). Ứng dụng có thể dùng [Binder](#binder) để gọi một [system service](#system-service).

[A](#a) · [B](#b) · [C](#c) · [D](#d) · [E](#e) · [F](#f) · [G](#g) · [H](#h) · [I](#i) · [J](#j) · [K](#k) · [L](#l) · [M](#m) · [N](#n) · [O](#o) · [P](#p) · [R](#r) · [S](#s) · [T](#t) · [U](#u) · [V](#v) · [W](#w) · [X](#x) · [Z](#z)

**Nếu bắt đầu từ [phụ lục của sách](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=31)**, bạn có thể tra nhanh các nhóm sau.

- Phần cứng gồm [PCB](#pcb), [GPU](#gpu), [DSP](#dsp), [ISP](#isp), [ROM](#rom), [Boot ROM](#boot-rom) và [Device Tree](#device-tree).
- Khi tìm hiểu quá trình xác minh lúc khởi động, xem [Secure Boot](#secure-boot) và [AVB](#avb).
- Kết nối gồm [Wi-Fi](#wi-fi) và [Bluetooth](#bluetooth). Khi tìm hiểu đa phương tiện, xem [Audio](#audio), [Video](#video) và [Codec](#codec).
- Khi đọc báo cáo kiểm thử thiết bị, xem [xTS](#xts) và [Certification](#certification).
- Danh tính và phân quyền gồm [PID](#pid), [TID](#tid), [UID](#uid) và [GID](#gid).
- Khi đọc tài liệu dự án, xem [OEM](#oem), [MVP](#mvp), [GTS](#gts) và [WSL](#wsl). Liên kết cuối mỗi định nghĩa dẫn đến bài học liên quan.

## Những tên dễ nhầm

| Khi bạn thấy | Cách phân biệt trong bài |
|---|---|
| CarSettings, com.android.car.settings, PID | Dùng tên module để dựng ứng dụng, tên gói để tra cứu ứng dụng đã cài và PID để theo dõi process đang chạy. |
| product, product.img, /product | `product` là [partition](#partition) trên thiết bị. `product.img` là [image](#image) chứa nội dung đã chuẩn bị cho nó. `/product` là [mount point](#mount-point) khi Android chạy. |
| user, UID, userdebug | `user` có thể chỉ người dùng Android hoặc kiểu bản dựng phát hành. UID là mã người dùng Linux. `userdebug` là bản dựng hỗ trợ gỡ lỗi. |
| system_server và SystemServer | Tên có dấu gạch dưới chỉ process. Tên viết hoa liền chỉ lớp Java khởi tạo các dịch vụ trong đó. |
| Repo manifest, AndroidManifest.xml, VINTF manifest | Lần lượt trả lời ba câu hỏi “Lấy kho mã nào?”, “Ứng dụng khai báo gì?” và “Hệ thống cung cấp giao diện nào?”. |
| module và kernel module | Trong Soong, module là đơn vị dựng phần mềm. Kernel module là mã có thể nạp vào nhân Linux, thường nằm trong tệp `.ko`. |
| Build.MODEL và INFO_MAKE | `Build.MODEL` cho biết mẫu thiết bị chạy Android. `INFO_MAKE` cho biết thương hiệu xe do VHAL cung cấp. |
| root và root của checkout | Trong bài phân quyền, root là tài khoản UID 0. Gốc cây AOSP là thư mục chứa `build/envsetup.sh`. |

## A

### A/B

Thiết bị có hai bộ thành phần khởi động, gọi là slot A và slot B. Mỗi lần khởi động, máy chọn một trong hai bộ để chạy Android. Khi máy đang chạy từ slot A, trình cập nhật chuẩn bị bản mới ở slot B. Nếu bản mới không khởi động được, thiết bị có thể quay lại A. Xem thêm [Virtual A/B](#virtual-ab). · [Bài 18](../18-avb-ota-apex/README.md)

### AAOS

**Android Automotive OS**

Android chạy ngay trên máy tính của xe. Ứng dụng có thể dùng [Car API](#car-api) để đọc dữ liệu mà xe hỗ trợ và cho phép truy cập, kể cả khi không kết nối điện thoại. · [Bài 00](../00-nhap-mon/README.md)

### ABI

**Application Binary Interface**

Quy ước để các phần mềm đã biên dịch gọi được nhau, gồm cách truyền đối số, trả kết quả và bố trí dữ liệu trong bộ nhớ. Thư viện chỉ có mã cho `arm64-v8a` không chạy trực tiếp trên CPU `x86_64`. · [Bài 01](../01-phan-cung-bsp/README.md)

### action

Trong tệp `.rc` của Android, action là nhóm lệnh mà [init](#init) thực hiện khi điều kiện sau `on` thỏa mãn. Trong [Intent](#intent), đây là tên thao tác được yêu cầu, chẳng hạn `ACTION_VIEW` để xem nội dung. · [Bài 05](../05-boot/README.md)

### Activity

Trong ứng dụng Android, một Activity quản lý phần giao diện mà người dùng đang tương tác. Android có thể khởi tạo lớp này để người dùng thực hiện một tác vụ. Ví dụ, khi mở ứng dụng MyBrand, Android gọi `MainActivity.onCreate()` để ứng dụng chuẩn bị giao diện. · [Bài 00](../00-nhap-mon/README.md)

### Activity Manager

Nhóm chức năng hệ thống theo dõi process và vòng đời các thành phần ứng dụng. Lớp `ActivityManager` cung cấp API cho ứng dụng. Phía hệ thống có `ActivityManagerService` và `ActivityTaskManagerService` cùng đảm nhiệm công việc này. · [Bài 00](../00-nhap-mon/README.md)

### ADB

**Android Debug Bridge**

Bộ công cụ giúp máy phát triển gửi lệnh và trao đổi tệp với thiết bị Android. Trong `adb shell getprop ro.product.model`, bạn gõ lệnh trên máy phát triển, còn Android chạy `getprop` và trả về tên mẫu thiết bị. · [Lab 1](../lab-01-cuttlefish/README.md)

### AIDL

**Android Interface Definition Language**

AIDL cho hai bên một cách thống nhất để mô tả các hàm mà một process có thể gọi ở process khác. Bạn khai báo tên hàm, kiểu tham số và kết quả trong tệp `.aidl`. Trình biên dịch sinh mã đóng gói và chuyển lời gọi qua [Binder](#binder). Lập trình viên phía nhận vẫn phải viết phần xử lý nghiệp vụ. · [Bài 08](../08-binder-aidl/README.md)

### aidl_interface

Loại module mà bạn khai báo trong `Android.bp` để hệ thống tạo mã thư viện giao tiếp cho các ngôn ngữ được chọn. Với giao diện ổn định, module còn quản lý các phiên bản đã công bố. · [Bài 09](../09-hal-stable-aidl/README.md)

### AidlVehicleStub

Lớp Java này ở phía [CarService](#carservice). Nó chuyển yêu cầu đọc thuộc tính xe thành lời gọi đến [IVehicle](#ivehicle) và tiếp nhận kết quả trả về. · [Bài 19](../19-aaos-vhal/README.md)

### allowlist

Danh sách liệt kê rõ đối tượng hoặc thao tác được phép theo một quy tắc. Ví dụ, Android có thể yêu cầu khai báo từng quyền đặc quyền mà một ứng dụng cài sẵn được phép nhận. · [Lab 4](../lab-04-rro/README.md)

### am

**Activity Manager**

Công cụ dòng lệnh trên Android. Ví dụ, `adb shell am get-current-user` hỏi hệ thống người dùng nào đang hoạt động, còn `am start` yêu cầu mở một Activity. · [Bài 00](../00-nhap-mon/README.md)

### Android Auto

Điện thoại chạy ứng dụng tương thích và cung cấp trải nghiệm điều khiển qua màn hình xe. Một xe có thể hỗ trợ cả Android Auto và [AAOS](#aaos), hệ điều hành cài trực tiếp trên xe. · [Bài 19](../19-aaos-vhal/README.md)

### Android Platform

Tập hợp nhân hệ điều hành, thư viện, môi trường thực thi, dịch vụ và giao diện lập trình mà ứng dụng dựa vào. Sửa cách hệ thống cấp quyền là thay đổi nền tảng, còn đổi màu nút của MyBrand là thay đổi ứng dụng. · [Bài 00](../00-nhap-mon/README.md)

### Android.bp

File mà [Soong](#soong) đọc để biết loại module, tên, tệp nguồn và thư viện cần dùng. Trong [tệp mẫu](../lab-02-mybrand/mau/PlatformInfo/Android.bp.in), `android_app` cho biết cần tạo ứng dụng, còn `name` đặt tên module. · [Bài 13](../13-bp-mk/README.md)

### android.car-stubs

Thư viện này khai báo các lớp và phương thức của Car API giúp trình biên dịch kiểm tra mã gọi `android.car`. Khi ứng dụng chạy, hệ thống trên xe phải cung cấp phần thực thi tương ứng. · [Lab 3](../lab-03-platform-info/README.md)

### Android.mk

Trong hệ thống dựng Android kiểu Make, các biến như `LOCAL_MODULE` đặt tên cho thành phần cần tạo. Trong cây này, [Kati](#kati) xử lý các khai báo Make còn được sử dụng. · [Bài 13](../13-bp-mk/README.md)

### android_app

Khối `android_app { … }` trong `Android.bp` mô tả cách biên dịch mã nguồn, xử lý tài nguyên và đóng gói thành [APK](#apk). · [Bài 13](../13-bp-mk/README.md)

### ANDROID_HOST_OUT

Biến môi trường chứa đường dẫn đến kết quả chạy trên máy phát triển, chẳng hạn các công cụ trong `$ANDROID_HOST_OUT/bin`. Phần mềm chạy trên thiết bị có thư mục đầu ra riêng. · [Bài 14](../14-product-lunch/README.md)

### ANDROID_PRODUCT_OUT

Biến môi trường trỏ đến nơi hệ thống dựng Android đặt các tệp của thiết bị đã chọn. Sau khi dựng thành công, có thể tìm `product.img` tại `$ANDROID_PRODUCT_OUT/product.img` nếu cấu hình tạo partition này. · [Bài 14](../14-product-lunch/README.md)

### ANDROID_SERIAL

Bạn đặt biến môi trường này bằng mã thiết bị trong `adb devices`. Khi kết nối nhiều máy, ADB dùng giá trị này làm mặc định. Tùy chọn `adb -s` có thể chọn máy khác cho một lệnh. · [Lab 1](../lab-01-cuttlefish/README.md)

### AndroidManifest.xml

File này cho hệ thống biết ứng dụng có những thành phần nào, yêu cầu quyền gì và thành phần nào được mở từ bên ngoài. Ví dụ, khai báo `android:process=":probe"` yêu cầu chạy dịch vụ trong một process riêng của ứng dụng. · [Bài 04](../04-art-system-services/README.md)

### AndroidProducts.mk

Trong file này, bạn đăng ký danh sách tệp cấu hình sản phẩm qua `PRODUCT_MAKEFILES`. Hệ thống dựa vào danh sách này để tìm cấu hình ứng với tên bạn chọn bằng [lunch](#lunch). · [Bài 14](../14-product-lunch/README.md)

### ANR

**Application Not Responding**

Android báo ANR khi phát hiện ứng dụng không hoàn tất một công việc trong thời hạn quy định. Ví dụ, luồng giao diện chờ đọc dữ liệu quá lâu nên không xử lý được thao tác chạm. Process có thể vẫn còn chạy. · [Bài 03](../03-process-thread-memory/README.md)

### AOSP

**Android Open Source Project**

Dự án công bố mã nguồn nền tảng Android và công cụ để dựng hệ điều hành. Cây `android-16.0.0_r2` là bản mã bạn đang dùng để học và thử thay đổi Android. · [Bài 00](../00-nhap-mon/README.md)

### AOT

**Ahead-Of-Time**

[ART](#art) có thể chuyển mã DEX thành mã máy trước khi phương thức được gọi, chẳng hạn khi tối ưu ứng dụng lúc thiết bị rảnh. Việc này giảm công việc lúc chạy nhưng cần chỗ lưu mã đã biên dịch. · [Bài 04](../04-art-system-services/README.md)

### APEX

**Android Pony EXpress**

Gói `.apex` chứa các thành phần cấp thấp như thư viện hoặc chương trình hệ thống. Android xác minh và kích hoạt gói để các tệp bên trong xuất hiện dưới `/apex`. Ví dụ, `com.android.art` cung cấp môi trường thực thi ART. · [Bài 18](../18-avb-ota-apex/README.md)

### API

**Application Programming Interface**

Tập hợp thao tác mà một thành phần cung cấp cho mã khác sử dụng, kèm quy ước về đầu vào, kết quả và lỗi. Ví dụ, ứng dụng gọi `getPackageInfo()` để hỏi thông tin gói mà không phải tự đọc cơ sở dữ liệu của hệ thống. · [Bài 00](../00-nhap-mon/README.md)

### APK

**Android Package**

File `.apk` là đơn vị mà Android dùng để cài hoặc cập nhật ứng dụng. Nó chứa khai báo ứng dụng, tài nguyên và có thể chứa mã thực thi. Trong Lab 3, `MyBrandPlatformInfo.apk` là một trong nhiều file có thể được đưa vào cùng một [image](#image) có tên `product.img`. · [Bài 00](../00-nhap-mon/README.md)

### app

**Application**

Phần mềm cung cấp chức năng cho người dùng hoặc cho thành phần khác. CarSettings là ứng dụng cài đặt trên xe. Android có thể giữ ứng dụng đã cài trên đĩa ngay cả khi không có process nào của nó đang chạy. · [Bài 00](../00-nhap-mon/README.md)

### app_process64

Khi [init](#init) chạy chương trình này với tùy chọn `--zygote`, nó khởi tạo môi trường thực thi và chuyển điều khiển tới lớp [ZygoteInit](#zygoteinit). · [Bài 05](../05-boot/README.md)

### ApplicationPackageManager

Lớp này chạy trong process ứng dụng, nhận các lời gọi Java như `getPackageInfo()` và chuyển yêu cầu cần xử lý ở hệ thống qua [IPackageManager](#ipackagemanager). Đây là điểm bắt đầu hữu ích khi lần theo đường đi của lời gọi. · [Bài 04](../04-art-system-services/README.md)

### areaId

Trong VHAL, trường này xác định bộ phận mà giá trị áp dụng, chẳng hạn vùng ghế bên trái. Với thuộc tính chung cho cả xe như `INFO_MAKE`, dùng `areaId = 0`. · [Bài 19](../19-aaos-vhal/README.md)

### arm64

Tên Android dùng cho đích chạy mã máy AArch64. Trong cấu hình dựng hệ thống bạn gặp `arm64`, còn thư mục thư viện trong APK thường mang tên ABI là `arm64-v8a`. · [Bài 01](../01-phan-cung-bsp/README.md)

### ART

**Android Runtime**

Thành phần chạy mã DEX của ứng dụng, quản lý bộ nhớ và thu hồi đối tượng không còn dùng. ART có thể thông dịch mã hoặc biên dịch thành mã máy trước và trong lúc chạy. · [Bài 04](../04-art-system-services/README.md)

### AServiceManager_addService

Hàm trong thư viện Binder của NDK dùng để công bố một đối tượng dịch vụ dưới tên xác định. Sau khi đăng ký thành công, bên gọi có quyền phù hợp có thể tìm dịch vụ theo tên đó. · [Bài 10](../10-vintf/README.md)

### assertion

Mệnh đề mà bài kiểm thử yêu cầu phải đúng. Ví dụ, nếu dữ liệu giả lập đặt hãng xe là MyBrand, `assertEquals("MyBrand", make)` sẽ báo lỗi khi kết quả đọc khác giá trị đó. · [Bài 20](../20-testing-review/README.md)

### atest

Công cụ kiểm thử của AOSP nhận tên module, lớp hoặc phương thức kiểm thử, tìm quy trình dựng và chạy tương ứng rồi báo kết quả. Một số bài chạy trên máy phát triển, số khác cần thiết bị Android. · [Bài 20](../20-testing-review/README.md)

### Audio

Âm thanh mà thiết bị thu, xử lý hoặc phát. Ví dụ, khi ứng dụng phát nhạc qua loa, dữ liệu âm thanh có thể đi từ lớp `AudioTrack` qua dịch vụ `AudioFlinger` và Audio [HAL](#hal) tới phần cứng. Trên xe, hệ thống còn có thể định tuyến âm thanh đến từng vùng ghế.

### AVB

**Android Verified Boot**

Trong lúc khởi động, AVB giúp thiết bị kiểm tra bản Android sắp chạy có đúng là bản được tin cậy hay không. Thiết bị dùng khóa tin cậy để kiểm tra chữ ký và thông tin xác minh trong [vbmeta](#vbmeta). Từ đó, nó có thể phát hiện nội dung partition bị sửa và ngăn quay về phiên bản quá cũ theo chính sách thiết bị. · [Quy trình xác minh khởi động](https://source.android.com/docs/security/features/verifiedboot/boot-flow) · [Bài 18](../18-avb-ota-apex/README.md)

### AVC

**Access Vector Cache**

Đây là nơi [SELinux](#selinux) lưu kết quả xét quyền để dùng lại. Dòng `avc: denied` cho biết một yêu cầu không được chính sách cho phép. Xem thêm chế độ [enforcing](#enforcing) để biết thao tác có bị chặn thực sự hay không. · [Bài 16](../16-selinux/README.md)

## B

### backend

Cùng một giao diện có thể có nhiều cách thực hiện. Ví dụ, VHAL có thể lấy dữ liệu từ bộ mô phỏng hoặc xe thật. Trong trình biên dịch AIDL, backend là phần sinh mã cho từng ngôn ngữ. · [Bài 01](../01-phan-cung-bsp/README.md)

### baseline

Trạng thái đã biết trước khi thay đổi. Ghi lại phiên bản Android và thời gian khởi động ban đầu để đánh giá bản sửa có làm máy khởi động chậm hơn không. · [Lab 1](../lab-01-cuttlefish/README.md)

### Bash

**Bourne Again Shell**

Chương trình đọc và thực thi lệnh trong cửa sổ dòng lệnh hoặc trong tệp kịch bản. Khi bạn chạy `source build/envsetup.sh`, Bash nạp các hàm như `lunch` vào phiên hiện tại. · [Lab 1](../lab-01-cuttlefish/README.md)

### binary

Tệp có nội dung được mã hóa theo một định dạng dành cho máy xử lý. Trong ngữ cảnh dựng phần mềm, “a binary” thường chỉ chương trình đã biên dịch, ví dụ tệp thực thi `adb`. · [Bài 06](../06-treble-gki/README.md)

### Binder

Khi ứng dụng gọi `getPackageInfo()`, thông tin về gói do dịch vụ trong [system_server](#system_server) quản lý. Hai process có bộ nhớ riêng. **Binder chuyển yêu cầu và dữ liệu giữa hai process** để ứng dụng nhận kết quả qua một lời gọi hàm. [AIDL](#aidl) mô tả những hàm hai bên thống nhất sử dụng. · [Cơ chế Binder](https://source.android.com/docs/core/architecture/ipc/binder-overview) · [Bài 02](../02-linux-kernel/README.md)

### BINDER_WRITE_READ

Thư viện Binder dùng lệnh [ioctl](#ioctl) này để gửi các yêu cầu, nhận các thông báo từ nhân Linux hoặc làm cả hai trong một lần gọi. · [Bài 02](../02-linux-kernel/README.md)

### bindService

Ứng dụng yêu cầu Android thiết lập kết nối với một [Service](#service). Khi kết nối thành công, hệ thống chuyển đối tượng giao tiếp tới `onServiceConnected()`. · [Bài 08](../08-binder-aidl/README.md)

### Bionic

Android dùng Bionic để cung cấp thư viện C chuẩn, thư viện toán học và bộ nạp liên kết động. Chẳng hạn, chương trình C trên Android có thể gọi `open()` qua Bionic để mở tệp. · [Bài 02](../02-linux-kernel/README.md)

### blob

Trong công việc tích hợp thiết bị, “vendor blob” thường là tệp đã biên dịch do nhà cung cấp giao, chẳng hạn thư viện điều khiển camera. Cần biết tệp dùng cho phiên bản phần cứng nào. · [Bài 20](../20-testing-review/README.md)

### block device

Linux cung cấp cách đọc và ghi dữ liệu theo các khối có địa chỉ. Một thiết bị dạng khối có thể đại diện cho ổ lưu trữ thật hoặc một partition được ánh xạ từ nhiều vùng nhỏ. · [Bài 07](../07-partition-image/README.md)

### Blueprint

Thư viện mà [Soong](#soong) sử dụng để đọc tệp `.bp`, biểu diễn quan hệ giữa các module và sinh quy tắc dựng phần mềm. · [Bài 12](../12-soong-kati-ninja/README.md)

### Bluetooth

Công nghệ kết nối không dây tầm ngắn. Trên xe, điện thoại có thể dùng cấu hình A2DP (Advanced Audio Distribution Profile) để phát nhạc và HFP (Hands-Free Profile) để gọi rảnh tay. Nếu nghe được nhạc nhưng không gọi được, hãy kiểm tra kết nối HFP. · [Mã nguồn Bluetooth](../../packages/modules/Bluetooth/)

### board

Bảng mạch vật lý kết nối bộ xử lý, bộ nhớ và ngoại vi. Trong AOSP, cấu hình bo mạch mô tả cả các thiết bị ảo như Cuttlefish. · [Bài 01](../01-phan-cung-bsp/README.md)

### BoardConfig.mk

Trong file này, người tích hợp thiết bị khai báo các thông số kỹ thuật mà hệ thống dựng cần biết, như kiến trúc CPU, cách đóng gói nhân và giới hạn dung lượng partition. Xem [cấu hình Cuttlefish](../../device/google/cuttlefish/shared/BoardConfig.mk). · [Bài 13](../13-bp-mk/README.md)

### boot

Khi là động từ, boot chỉ quá trình từ khi máy bắt đầu chạy đến lúc hệ điều hành sẵn sàng. Trong tên `boot.img`, boot cho biết [image](#image) này chứa nhân Linux và có thể kèm dữ liệu khác tùy cấu hình. · [Bài 00](../00-nhap-mon/README.md)

### boot class path

Danh sách có thứ tự các tệp chứa lớp cốt lõi mà môi trường Android cung cấp cho chương trình, ví dụ `java.lang.String`. Thêm thư viện vào ứng dụng không tự thêm nó vào danh sách chung này. · [Lab 3](../lab-03-platform-info/README.md)

### Boot ROM

Nhà sản xuất chip đặt sẵn chương trình trong vùng nhớ chỉ đọc của chip để CPU chạy sau khi được đặt lại. Chương trình tìm và nạp giai đoạn khởi động tiếp theo, có thể kèm bước xác minh. · [Bài 05](../05-boot/README.md)

### bootloader

Phần mềm chuẩn bị phần cứng, chọn phiên bản hệ thống để khởi động, nạp nhân Linux vào bộ nhớ và chuyển quyền điều khiển cho nhân. · [Bài 05](../05-boot/README.md)

### bp2a

Trong `aosp_cf_x86_64_auto-bp2a-eng`, phần giữa chọn tập thiết lập phát hành. Ở bản `android-16.0.0_r2` đang học, `aosp_current` trỏ đến `bp2a`. · [Bài 14](../14-product-lunch/README.md)

### bring-up

Quá trình làm cho bo mạch mới chạy được hệ điều hành. Các mốc thường gồm có nhật ký khởi động, chạy được nhân Linux, gắn được partition và vào được Android. · [Bài 15](../15-bring-up/README.md)

### BSP

**Board Support Package**

Tập hợp phần mềm và cấu hình để hệ điều hành chạy trên một thiết kế phần cứng cụ thể. Gói có thể gồm bộ nạp khởi động, driver, mô tả phần cứng và mã tích hợp của nhà cung cấp. · [Bài 01](../01-phan-cung-bsp/README.md)

### bugreport

Gói dữ liệu tổng hợp nhật ký và trạng thái của nhiều dịch vụ hệ thống. Dùng `adb bugreport` sau khi tái hiện lỗi để lưu thông tin phục vụ điều tra. · [Bài 17](../17-debug/README.md)

### build

Khi bạn chạy `m CarSettings`, hệ thống build lấy mã nguồn và cấu hình, xử lý tài nguyên, biên dịch rồi đóng gói ứng dụng thành [APK](#apk). Khi build cả Android, hệ thống còn phải chọn các file sẽ cài, sắp xếp chúng và tạo các [image](#image) để triển khai lên thiết bị. Trong cụm “bản build hôm qua”, build chỉ kết quả của lần chạy đó. · [Bài 00](../00-nhap-mon/README.md)

### Build.MODEL

Trường Java cung cấp tên mẫu thiết bị mà Android công bố cho người dùng. Trên xe, thông tin này có thể mô tả máy tính chạy Android. Để hỏi thương hiệu xe, xem [INFO_MAKE](#info_make). · [Bài 19](../19-aaos-vhal/README.md)

### bundle

Trong bài Cuttlefish, đây là tập công cụ hoặc dữ liệu phân phối chung. Cần ghép công cụ chạy trên máy phát triển với bản Android cho VM tương thích. · [Lab 1](../lab-01-cuttlefish/README.md)

### bus

Cơ chế kết nối các thành phần phần cứng theo quy tắc chung. Ví dụ, bộ xử lý có thể đọc dữ liệu từ cảm biến qua bus I²C. · [Bài 01](../01-phan-cung-bsp/README.md)

## C

### cache

Nơi giữ lại dữ liệu để lần sau lấy nhanh hơn. Ví dụ, sau lần đọc tệp đầu tiên, Linux có thể phục vụ lần đọc tiếp theo từ RAM thay vì truy cập thiết bị lưu trữ. · [Bài 04](../04-art-system-services/README.md)

### callback

Hàm hoặc đối tượng mà bên yêu cầu cung cấp để bên xử lý thông báo khi có sự kiện hay kết quả. Ví dụ, VHAL gọi `onGetValues()` khi có kết quả đọc thuộc tính xe. · [Bài 08](../08-binder-aidl/README.md)

### caller

Thành phần khởi tạo một lời gọi. Trong Binder transaction, dịch vụ có thể dùng `Binder.getCallingUid()` để biết danh tính Linux của bên gọi trực tiếp khi xét quyền. · [Bài 04](../04-art-system-services/README.md)

### Car API

Các lớp trong `android.car` cho phép ứng dụng AAOS dùng chức năng của xe. Ví dụ, ứng dụng đọc thuộc tính qua [CarPropertyManager](#carpropertymanager). · [Bài 19](../19-aaos-vhal/README.md)

### CAR_INFO

Tên đầy đủ là `android.car.permission.CAR_INFO`. Ứng dụng dùng quyền này để đọc một số thông tin như thương hiệu xe. Từng thuộc tính có yêu cầu quyền riêng. · [Bài 19](../19-aaos-vhal/README.md)

### CarPropertyManager

Qua lớp Java này, ứng dụng có thể đọc, ghi hoặc đăng ký nhận thay đổi của thuộc tính khi xe hỗ trợ và ứng dụng có quyền. Ví dụ, đọc `INFO_MAKE` với mã khu vực bằng 0. · [Bài 19](../19-aaos-vhal/README.md)

### CarPropertyService

Thành phần trong CarService nhận yêu cầu từ ứng dụng, kiểm tra quyền và phối hợp với lớp giao tiếp phần cứng để lấy hoặc thay đổi dữ liệu xe. · [Bài 19](../19-aaos-vhal/README.md)

### CarPropertyValue

Đối tượng này lưu một giá trị cùng mã thuộc tính, khu vực áp dụng, trạng thái và thời điểm đo. Khi đọc cảm biến, cần xét cả trạng thái để biết giá trị có dùng được hay không. · [Bài 19](../19-aaos-vhal/README.md)

### CarService

Tập hợp dịch vụ Android quản lý các chức năng riêng của xe. Ví dụ, yêu cầu đọc hãng xe đi từ ứng dụng qua CarService tới [VHAL](#vhal). · [Bài 19](../19-aaos-vhal/README.md)

### CarSettings

Tên module trong [Android.bp](../../packages/apps/Car/Settings/Android.bp). Dùng `m CarSettings` để dựng module và `pm path com.android.car.settings` trên Android để tìm gói đã cài. · [Bài 00](../00-nhap-mon/README.md)

### CarSystemUI

Thành phần hiển thị các phần điều khiển chung của hệ thống như thanh trạng thái và thanh điều hướng trên xe. Đây là nơi cần xem khi lỗi xuất hiện trên nhiều màn hình ứng dụng. · [Bài 17](../17-debug/README.md)

### cc_binary

Soong biên dịch các tệp nguồn và liên kết thư viện thành một tệp thực thi. Ví dụ, chương trình dịch vụ phần cứng có thể được khai báo bằng `cc_binary`. · [Bài 13](../13-bp-mk/README.md)

### CDD

**Compatibility Definition Document**

Tài liệu này mô tả yêu cầu mà thiết bị phải đáp ứng cho một phiên bản Android. [CTS](#cts) tự động kiểm tra nhiều yêu cầu trong đó, còn một số yêu cầu cần đánh giá bổ sung. · [Bài 20](../20-testing-review/README.md)

### Certificate

Chứng chỉ số gắn khóa công khai với thông tin về chủ thể. Ví dụ, Android dùng chứng chỉ ký [APK](#apk) để nhận diện bên ký ứng dụng khi kiểm tra bản cập nhật. Để tra quy trình chứng nhận thiết bị, xem [Certification](#certification).

### Certification

Quá trình đánh giá và xác nhận thiết bị đáp ứng yêu cầu của một chương trình cụ thể. Khi đánh giá tính tương thích Android, nhóm dự án đối chiếu thiết bị với [CDD](#cdd), chạy [CTS](#cts) và thực hiện các bài [CTS Verifier](#cts-verifier) áp dụng cho thiết bị. Kết quả CTS riêng lẻ chưa đủ để kết luận thiết bị được cấp phép sử dụng [GMS](#gms). Xem thêm [xTS](#xts).

### CF

**Cuttlefish**

Trong tên sản phẩm như `aosp_cf_x86_64_auto`, phần `cf` cho biết đích là thiết bị ảo [Cuttlefish](#cuttlefish). · [Bài 01](../01-phan-cung-bsp/README.md)

### checkout

Các tệp đã được lấy từ kho quản lý phiên bản và đặt trên máy để đọc, sửa hoặc biên dịch. Một cây AOSP thường gồm nhiều kho Git do [Repo](#repo) phối hợp. · [Bài 00](../00-nhap-mon/README.md)

### class loader

Thành phần tìm và nạp định nghĩa lớp Java khi chương trình chạy. Dù biên dịch thành công, ứng dụng vẫn có thể gặp `ClassNotFoundException` nếu bộ nạp không tìm được lớp trên thiết bị. · [Lab 2](../lab-02-mybrand/README.md)

### classpath

Danh sách thư mục hoặc tệp thư viện mà công cụ dùng để tìm lớp. Thư viện có trong danh sách lúc biên dịch chưa chắc đã có mặt lúc chạy. · [Bài 12](../12-soong-kati-ninja/README.md)

### client

Thành phần chủ động gửi yêu cầu đến bên xử lý. Trong ví dụ Binder, ứng dụng là client khi gọi dịch vụ để lấy thông tin process. · [Bài 02](../02-linux-kernel/README.md)

### cmd

Công cụ dòng lệnh chuyển các đối số cho dịch vụ hệ thống tương ứng. Ví dụ, `adb shell cmd overlay list` yêu cầu dịch vụ quản lý overlay liệt kê các gói đã biết. · [Bài 00](../00-nhap-mon/README.md)

### Codec

Bộ mã hóa hoặc giải mã dữ liệu [âm thanh](#audio) hay [video](#video). Ví dụ, một tệp MP4 có thể chứa hình ảnh mã hóa theo H.264 và âm thanh mã hóa theo AAC. Trình phát tách hai luồng rồi dùng bộ giải mã tương ứng cho từng luồng. · [MediaCodec](#mediacodec)

### commit

Mỗi commit trong Git lưu trạng thái tệp tại một thời điểm cùng tác giả, lời mô tả và liên kết đến lịch sử trước đó. Mã định danh commit giúp người khác lấy lại chính xác phiên bản đang xét. · [Bài 11](../11-source-tree/README.md)

### COMMON_LUNCH_CHOICES

Biến Make liệt kê một số tổ hợp sản phẩm, cấu hình phát hành và biến thể. Việc một tên xuất hiện ở đây chưa đảm bảo mọi thành phần của tổ hợp đều có trong cây mã hiện tại. · [Bài 14](../14-product-lunch/README.md)

### compatibility matrix

Tài liệu VINTF khai báo những gì một phía yêu cầu phía kia cung cấp. Ví dụ, hệ thống có thể yêu cầu một HAL ở dải phiên bản nhất định. Đối chiếu với [manifest](#manifest) để biết thiết bị cung cấp gì. · [Bài 10](../10-vintf/README.md)

### component

Đơn vị mà Android có thể kích hoạt theo chức năng, như Activity để hiển thị giao diện hoặc Service để cung cấp dịch vụ. Tên thành phần thường viết dưới dạng `tên_gói/tên_lớp`. · [Bài 00](../00-nhap-mon/README.md)

### context

Trong SELinux, context là nhãn gắn với process hoặc tài nguyên. Trong nhật ký từ chối truy cập, `scontext` là nhãn bên yêu cầu và `tcontext` là nhãn đối tượng đích. Trong mã Java, `Context` lại là lớp cung cấp quyền truy cập tài nguyên và dịch vụ Android. · [Bài 16](../16-selinux/README.md)

### copy-on-write

Hai process có thể cùng đọc một trang bộ nhớ. Khi một bên cần sửa trang được chia sẻ theo cơ chế này, hệ điều hành tạo bản riêng cho bên ghi. Cách đó giúp Zygote tạo process con mà chưa cần sao chép toàn bộ bộ nhớ. · [Bài 04](../04-art-system-services/README.md)

### CPU

**Central Processing Unit**

Phần cứng thực thi các lệnh máy, chẳng hạn tính toán và so sánh. Linux quyết định luồng nào được sử dụng từng lõi CPU tại mỗi thời điểm. · [Bài 01](../01-phan-cung-bsp/README.md)

### crash

Một process đang chạy bị dừng bất thường do lỗi. Ví dụ, một ngoại lệ Java không được xử lý có thể khiến Android kết thúc process ứng dụng. Tra nhật ký tại thời điểm xảy ra lỗi để tìm nguyên nhân. · [Bài 05](../05-boot/README.md)

### CTS

**Compatibility Test Suite**

Bộ kiểm thử này kiểm tra hành vi quan sát được của thiết bị theo yêu cầu tương thích Android, chẳng hạn kết quả trả về của API. Xem thêm [CDD](#cdd) và [VTS](#vts). · [Bài 20](../20-testing-review/README.md)

### CTS Verifier

Ứng dụng bổ sung cho [CTS](#cts) với các bài kiểm thử cần người thao tác hoặc quan sát. Ví dụ, khi kiểm tra đầu ra âm thanh, người thử có thể cần nghe và xác nhận âm thanh phát đúng loa. · [Mã nguồn CTS Verifier](../../cts/apps/CtsVerifier/)

### Cuttlefish

Công cụ của AOSP cho phép khởi động và thử bản Android trên VM. Bạn có thể sửa hệ thống, chạy thử và kết nối bằng ADB khi chưa có bo mạch thật. · [Bài 01](../01-phan-cung-bsp/README.md)

### CVD

**Cuttlefish Virtual Device**

Một máy Android ảo được tạo bằng Cuttlefish. Một máy phát triển có thể chạy nhiều thiết bị ảo, mỗi thiết bị có trạng thái và kết nối ADB riêng. · [Lab 1](../lab-01-cuttlefish/README.md)

## D

### DAC

**Discretionary Access Control**

Linux xét danh tính chủ sở hữu, nhóm và quyền đọc, ghi, thực thi của tệp. Ví dụ, chủ sở hữu có thể cho phép nhóm cùng đọc. SELinux vẫn có thể áp dụng thêm giới hạn. · [Bài 16](../16-selinux/README.md)

### daemon

Chương trình thường chạy lâu dài và chờ xử lý yêu cầu hoặc sự kiện. Ví dụ, `adbd` trên Android nhận kết nối từ công cụ ADB. · [Bài 04](../04-art-system-services/README.md)

### Dashboard

Trong MyBrand, đây là nơi xem thông tin thiết bị, process và dữ liệu xe. Trong [tệp tài nguyên](../lab-02-mybrand/mau/PlatformInfo/res/values/strings.xml), `Dashboard` còn là tên nhóm tài nguyên được phép thay thế bằng overlay. · [Lab 3](../lab-03-platform-info/README.md)

### debug

Quá trình tái hiện hiện tượng, thu thập bằng chứng, khoanh vùng nguyên nhân và kiểm chứng bản sửa. Ví dụ, đối chiếu thời điểm bấm nút với nhật ký của ứng dụng và dịch vụ. · [Bài 17](../17-debug/README.md)

### DefaultVehicleHal

Lớp triển khai VHAL tham chiếu trong AOSP tiếp nhận lời gọi qua giao diện `IVehicle`, xử lý phần giao tiếp chung và chuyển yêu cầu đến thành phần cung cấp dữ liệu cho từng loại xe hoặc máy mô phỏng. · [Bài 19](../19-aaos-vhal/README.md)

### denial

Trong SELinux, chính sách không cho phép một thao tác giữa hai đối tượng có nhãn xác định. Đọc quyền trong dấu ngoặc nhọn của `avc: denied` để biết thao tác nào bị từ chối. · [Bài 16](../16-selinux/README.md)

### dependency

Module A phụ thuộc B nếu cần đầu ra của B để dựng hoặc hoạt động. Ví dụ, mã MyBrand gọi API xe cần khai báo thư viện chứa chữ ký các lớp `android.car`. · [Bài 12](../12-soong-kati-ninja/README.md)

### deprecated

Khi một API có dấu `@Deprecated`, tác giả khuyến cáo tránh dùng nó trong mã mới. Tính năng có thể vẫn hoạt động để giữ tương thích với mã cũ. Khi viết mã mới, hãy xem khuyến nghị thay thế và phiên bản Android tương ứng. · [Bài 01](../01-phan-cung-bsp/README.md)

### descriptor

Một mục dữ liệu trong [vbmeta](#vbmeta) cho biết cách xác minh một partition hoặc cách đi tiếp tới bản ghi xác minh khác. Trong Linux, [file descriptor](#file-descriptor) có nghĩa riêng. · [Bài 18](../18-avb-ota-apex/README.md)

### device

Máy thật hoặc VM sẽ chạy bản Android. Trong cấu hình dựng, tên thiết bị như `vsoc_x86_64_only` dùng để chọn thông số kỹ thuật. Nhiều sản phẩm có thể cùng dùng một cấu hình thiết bị. · [Bài 14](../14-product-lunch/README.md)

### device node

Điểm truy cập mà Linux cung cấp trong cây thư mục để chương trình làm việc với driver. Ví dụ, chương trình có thể mở `/dev/binder` để giao tiếp với driver Binder. · [Bài 02](../02-linux-kernel/README.md)

### Device Tree

Cây thiết bị ([DT](#dt)) mô tả phần cứng trên bo mạch cho nhân Linux. Ví dụ, một nút mô tả cảm biến có thể dùng thuộc tính `compatible` để giúp Linux tìm [driver](#driver) phù hợp và `reg` để chỉ địa chỉ cảm biến trên bus I²C. Khi khởi động, [bootloader](#bootloader) có thể áp dụng [DTBO](#dtbo) cho [DTB](#dtb) gốc rồi chuyển cây đã cập nhật cho nhân Linux. · [Bài 01](../01-phan-cung-bsp/README.md)

### DEX

**Dalvik Executable**

Tệp như `classes.dex` chứa định nghĩa lớp và mã lệnh dành cho môi trường thực thi Android. ART có thể chạy mã này trên các kiến trúc CPU khác nhau. · [Bài 04](../04-art-system-services/README.md)

### diff

Kết quả so sánh hiển thị phần thêm, xóa hoặc sửa giữa hai trạng thái. Trong kết quả `git diff`, dòng bắt đầu bằng `+` thường là phần thêm và `-` là phần bỏ. · [Bài 20](../20-testing-review/README.md)

### DLKM

**Dynamically Loadable Kernel Module**

Phần mã đã biên dịch có thể nạp vào nhân Linux khi cần, thường nằm trong tệp `.ko`. Phân vùng `vendor_dlkm` có thể chứa các module của nhà cung cấp. · [Bài 07](../07-partition-image/README.md)

### dm-verity

Khi đọc một khối, nhân kiểm tra giá trị băm của nó theo cây băm có gốc đã được xác thực. Nhờ đó hệ thống phát hiện dữ liệu bị thay đổi mà không cần đọc hết partition trước mỗi lần dùng. · [Bài 18](../18-avb-ota-apex/README.md)

### domain

Trong SELinux, domain là kiểu bảo mật áp dụng cho process. Chính sách quy định process trong domain nào được phép đọc tệp, gọi dịch vụ hoặc thao tác với thiết bị nào. · [Bài 16](../16-selinux/README.md)

### driver

Phần mềm chuyển yêu cầu chung của hệ điều hành thành thao tác cụ thể với thiết bị. Ví dụ, driver cảm biến biết cách đọc thanh ghi của chip. · [Bài 02](../02-linux-kernel/README.md)

### DSP

**Digital Signal Processor**

Bộ xử lý chuyên thực hiện tính toán trên chuỗi tín hiệu. Ví dụ, DSP có thể lọc nhiễu âm thanh trước khi dữ liệu tới ứng dụng gọi điện. · [Bài 01](../01-phan-cung-bsp/README.md)

### DT

**Device Tree**

Tên viết tắt của [Device Tree](#device-tree). Tệp `.dts` thường mô tả một bo mạch và có thể dùng lại các mô tả chung từ tệp `.dtsi`. Trình biên dịch tạo [DTB](#dtb) từ mã nguồn này. · [Bài 01](../01-phan-cung-bsp/README.md)

### DTB

**Device Tree Blob**

Kết quả biên dịch mô tả phần cứng thành dữ liệu mà bộ nạp khởi động có thể chuyển cho nhân Linux. Tệp thường có đuôi `.dtb`. · [Bài 01](../01-phan-cung-bsp/README.md)

### DTBO

**Device Tree Blob Overlay**

Dữ liệu nhị phân dùng để thêm hoặc sửa một phần mô tả phần cứng gốc. Ví dụ, hai phiên bản bo mạch chung thiết kế có thể dùng các phần bổ sung khác nhau cho màn hình. · [Bài 01](../01-phan-cung-bsp/README.md)

### dumpsys

Lệnh này yêu cầu một dịch vụ xuất thông tin chẩn đoán. Ví dụ, `adb shell dumpsys meminfo` cho biết tình hình sử dụng bộ nhớ tại lúc truy vấn. · [Bài 03](../03-process-thread-memory/README.md)

### dynamic partitions

Android quản lý các [logical partition](#logical-partition) như `system` và `product` bên trong [super](#super). Khi cập nhật, hệ thống có thể thay đổi kích thước các partition này trong giới hạn dung lượng cho phép. · [Phân vùng động](https://source.android.com/docs/core/ota/dynamic_partitions/implement) · [Bài 07](../07-partition-image/README.md)

## E

### enforcing

Thao tác bị chính sách từ chối sẽ bị chặn đối với miền đang thực thi chính sách. Ở chế độ `permissive`, SELinux ghi nhận vi phạm nhưng cho thao tác đó đi qua bước kiểm tra này. · [Bài 16](../16-selinux/README.md)

### eng

**Engineering**

Bản Android bật nhiều công cụ hỗ trợ thử nghiệm và gỡ lỗi. Có thể dùng để khảo sát hệ thống lúc tích hợp ban đầu. Hiệu năng và quyền truy cập có thể khác bản phát hành. · [Bài 14](../14-product-lunch/README.md)

### envsetup.sh

Nạp `build/envsetup.sh` bằng `source` để các hàm như `lunch`, `m` và `get_build_var` có hiệu lực trong cửa sổ dòng lệnh đang dùng. · [Bài 14](../14-product-lunch/README.md)

### exec

Bạn sẽ gặp tên này trong cả mã hệ thống Linux và file `.rc` của Android. Trong Linux, họ hàm `exec` thay mã và không gian địa chỉ của process bằng chương trình mới, giữ nguyên PID. Riêng lệnh `exec` trong tệp Android init yêu cầu init chạy chương trình con và chờ nó kết thúc. · [Bài 05](../05-boot/README.md)

## F

### FakeVehicleHardware

Thành phần trả về dữ liệu cấu hình sẵn hoặc mô phỏng thay đổi thuộc tính. Dùng để thử luồng đọc thông tin xe mà không cần kết nối đến xe thật. · [Bài 19](../19-aaos-vhal/README.md)

### FCM

**Framework Compatibility Matrix**

Phần khai báo yêu cầu mà nền tảng đặt ra cho phần mềm thiết bị, ví dụ các phiên bản HAL hỗ trợ. Cấp FCM cho biết bộ yêu cầu dùng để kiểm tra tương thích. · [Bài 10](../10-vintf/README.md)

### FD

**File Descriptor**

Tên viết tắt của [file descriptor](#file-descriptor). Ví dụ, `fd = 5` nghĩa là chương trình dùng số 5 để tham chiếu tới một tài nguyên đang mở trong process đó. · [Bài 02](../02-linux-kernel/README.md)

### file descriptor

Số nguyên mà nhân cấp cho process để truy cập tệp, thiết bị hoặc kết nối đang mở. Sau `open()`, chương trình truyền số này cho `read()` và cuối cùng gọi `close()`. · [Bài 02](../02-linux-kernel/README.md)

### filesystem

Khi bạn mở một file bằng tên, làm sao Linux biết cần đọc đoạn dữ liệu nào trên ổ lưu trữ? Filesystem quy định **cách lưu nội dung và cách tìm lại từng file** qua tên, thư mục, quyền truy cập và vị trí dữ liệu. Với `product.img`, bước build đã tạo cấu trúc đó từ trước. Trong [fstab của Cuttlefish](../../device/google/cuttlefish/shared/config/fstab.in), `erofs` và `ext4` là hai định dạng filesystem được khai báo cho `product`. · [Bài 07](../07-partition-image/README.md)

### fingerprint

Thuộc tính `ro.build.fingerprint` kết hợp thông tin sản phẩm, phiên bản và bản dựng. Đọc bằng `adb shell getprop ro.build.fingerprint` để kiểm tra máy đang chạy bản nào. · [Lab 1](../lab-01-cuttlefish/README.md)

### firmware

Mã chạy ngay trên bộ điều khiển hoặc thiết bị chuyên dụng. Ví dụ, chip Wi-Fi có thể chạy firmware riêng, còn driver Linux trên CPU chính trao đổi lệnh với chip đó. · [Bài 01](../01-phan-cung-bsp/README.md)

### flash

Khi một đồng nghiệp yêu cầu “flash an image”, họ muốn bạn **ghi nội dung của [image](#image) lên vùng lưu trữ đích của thiết bị**. Build lại `product.img` chỉ tạo file trên máy tính. Flash thay đổi dữ liệu trên thiết bị và có thể ghi đè bản cũ. Khi là danh từ, flash còn chỉ loại bộ nhớ giữ được dữ liệu sau khi tắt nguồn. · [Bài 15](../15-bring-up/README.md)

### fork

Lời gọi Linux tạo một process mới có PID riêng và trạng thái ban đầu kế thừa từ process cha. [Zygote](#zygote) tận dụng cơ chế [copy-on-write](#copy-on-write) để chia sẻ bộ nhớ ban đầu. · [Bài 04](../04-art-system-services/README.md)

### fragment

Trong VINTF, một fragment là phần khai báo do một thành phần đóng góp vào [manifest](#manifest) chung. Một dịch vụ có thể cung cấp riêng phần XML mô tả giao diện, phiên bản và tên dịch vụ. VINTF kết hợp các phần này để xác định thiết bị công bố những gì. · [Bài 10](../10-vintf/README.md)

### framework

Các lớp và dịch vụ cung cấp chức năng chung cho ứng dụng như quản lý cửa sổ, gói cài đặt và tài nguyên. Nhiều phần của khung này nằm trong `frameworks/base`. · [Bài 00](../00-nhap-mon/README.md)

### freeze

Với Stable AIDL, nhóm phát triển lưu định nghĩa của một phiên bản để các bên dùng chung và công cụ kiểm tra tương thích về sau. Phần xử lý bên trong vẫn có thể được sửa. · [Bài 09](../09-hal-stable-aidl/README.md)

### fstab

**File System Table**

Khi khởi động, Android đọc các quy tắc trong file này để biết cần [mount](#mount) nguồn dữ liệu nào, ở đường dẫn nào và bằng cách nào. Trong dòng `product /product erofs ro` của [Cuttlefish](../../device/google/cuttlefish/shared/config/fstab.in), bốn trường lần lượt chỉ partition, đường dẫn truy cập, định dạng hệ thống tệp và chế độ chỉ đọc. Trường tiếp theo chỉ các tùy chọn dành cho Android. · [Bài 07](../07-partition-image/README.md)

## G

### GC

**Garbage Collection**

ART tìm và thu hồi vùng nhớ của đối tượng không còn truy cập được. Nếu một danh sách tĩnh vẫn giữ tham chiếu tới màn hình cũ, bộ thu gom có thể chưa giải phóng được nó. · [Bài 03](../03-process-thread-memory/README.md)

### genrule

Loại module khai báo đầu vào, công cụ, lệnh và tệp đầu ra. Ví dụ, một quy tắc có thể đọc cấu hình sản phẩm để sinh tệp tiêu đề C trước khi biên dịch. · [Bài 13](../13-bp-mk/README.md)

### get_build_var

Sau khi chọn sản phẩm, `get_build_var TARGET_ARCH` cho biết kiến trúc CPU mà hệ thống đang tạo mã cho. · [Bài 14](../14-product-lunch/README.md)

### getenforce

Chạy `adb shell getenforce` để biết chế độ toàn hệ thống. Kết quả `Enforcing` nghĩa là hệ thống đang thực thi chính sách kiểm soát truy cập. · [Bài 16](../16-selinux/README.md)

### getPackageInfo

Ứng dụng truyền tên gói và yêu cầu thông tin cho PackageManager, nhận về đối tượng `PackageInfo` nếu gói tồn tại và có thể tra cứu. Ví dụ, đọc phiên bản đã cài. · [Bài 04](../04-art-system-services/README.md)

### getprop

Lệnh này đọc các [property](#property) mà hệ thống Android cung cấp. Ví dụ, `adb shell getprop ro.product.model` trả về mẫu thiết bị. Để đọc thuộc tính của xe, ứng dụng dùng [Car API](#car-api). · [Bài 01](../01-phan-cung-bsp/README.md)

### getValues

Trong [IVehicle](../../hardware/interfaces/automotive/vehicle/aidl/android/hardware/automotive/vehicle/IVehicle.aidl), bên gọi gửi danh sách yêu cầu. VHAL trả kết quả qua một hoặc nhiều lần gọi `onGetValues()`, dùng [requestId](#requestid) để ghép từng kết quả. · [Bài 09](../09-hal-stable-aidl/README.md)

### GiB

**Gibibyte**

1 GiB bằng 1.024 MiB hay 1.073.741.824 byte. Khi so sánh dung lượng lưu trữ, lưu ý 1 GB theo hệ thập phân chỉ bằng 1.000.000.000 byte. · [Bài 03](../03-process-thread-memory/README.md)

### GID

**Group Identifier**

Đây là số Linux dùng để nhận diện một nhóm người dùng. Linux dùng nhóm để chia sẻ quyền truy cập. Một process có thể thuộc nhiều nhóm, chẳng hạn một nhóm được quyền đọc một tệp thiết bị cụ thể. · [Bài 03](../03-process-thread-memory/README.md)

### Git

Git lưu lịch sử các lần thay đổi trong một kho mã. Ví dụ, `git log` xem lịch sử và `git diff` xem phần đang sửa. AOSP gồm nhiều kho Git. · [Bài 11](../11-source-tree/README.md)

### GKI

**Generic Kernel Image**

Nhiều thiết bị có thể dùng chung một bản [kernel](#kernel) đã build, trong khi mã hỗ trợ từng chip và bo mạch được đóng gói thành [kernel module](#kernel-module) riêng. Nhà cung cấp có thể bổ sung driver qua [KMI](#kmi) phù hợp. · [Bài 06](../06-treble-gki/README.md)

### GMS

**Google Mobile Services**

Các thành phần Google cung cấp theo thỏa thuận riêng, có thể gồm Google Play và Google Play services. Tự dựng AOSP không tự động đưa bộ này lên thiết bị. · [Bài 20](../20-testing-review/README.md)

### GPU

**Graphics Processing Unit**

Phần cứng chuyên thực hiện nhiều phép tính song song, chẳng hạn tô màu và xử lý điểm ảnh để dựng giao diện hoặc cảnh 3D. · [Bài 01](../01-phan-cung-bsp/README.md)

### gRPC

Thư viện này cho phép chương trình gọi phương thức của dịch vụ khác qua kênh truyền dữ liệu. Trong bài xe ảo, yêu cầu có thể đi từ máy Android ảo tới chương trình mô phỏng trên máy phát triển. · [Bài 19](../19-aaos-vhal/README.md)

### GRPCVehicleHardware

Trong cấu hình Cuttlefish của bài 19, lớp này nhận yêu cầu phía Android và chuyển qua gRPC tới dịch vụ chạy trên máy chủ mô phỏng xe. · [Bài 19](../19-aaos-vhal/README.md)

### GTS

**GMS Test Suite**

Trong ngữ cảnh chứng nhận thiết bị, [GTS](https://emteria.com/blog/gts-google) kiểm tra các yêu cầu liên quan đến [Google Mobile Services](#gms). Phạm vi cụ thể phụ thuộc chương trình đối tác. Khi tự học trên AOSP, xem [CTS](#cts) và [VTS](#vts). · [Bài 20](../20-testing-review/README.md)

### guest

Hệ điều hành chạy bên trong VM. Trong bài Cuttlefish, Android là guest. Lệnh sau `adb shell` chạy trong môi trường Android này. · [Bài 01](../01-phan-cung-bsp/README.md)

## H

### HAL

**Hardware Abstraction Layer**

Khi Android cần đọc dữ liệu từ phần cứng, nó gọi một giao diện đã thống nhất cho loại phần cứng đó. Nhờ HAL, Android có thể giữ nguyên cách gọi khi nhà sản xuất thay chip. Nhà cung cấp triển khai giao diện đó. Ví dụ, cùng yêu cầu đọc thông tin xe có thể lấy dữ liệu từ xe thật hoặc bộ mô phỏng. · [Bài 02](../02-linux-kernel/README.md)

### HEAD

Thường trỏ tới nhánh đang làm việc, hoặc trực tiếp tới một commit khi ở trạng thái tách nhánh. `git rev-parse HEAD` cho biết mã commit hiện tại trong kho đang xét. · [Bài 11](../11-source-tree/README.md)

### header

Trong C/C++, tệp `.h` khai báo kiểu và hàm cho mã khác sử dụng. Trong `boot.img`, header là phần đầu chứa thông tin như phiên bản định dạng và kích thước các thành phần. · [Bài 13](../13-bp-mk/README.md)

### heap

Nơi lưu đối tượng và dữ liệu được tạo trong lúc chương trình chạy. Ví dụ, ART cấp phát đối tượng Java trên vùng nhớ do nó quản lý và thu hồi khi đối tượng không còn được tham chiếu tới. · [Bài 03](../03-process-thread-memory/README.md)

### HIDL

**HAL Interface Definition Language**

Các giao diện cũ dùng tệp `.hal` để mô tả cách gọi phần cứng. Khi đọc mã mới, bạn thường gặp [Stable AIDL](#stable-aidl) và tệp `.aidl`. · [Bài 10](../10-vintf/README.md)

### HOME

Android dùng `CATEGORY_HOME` kết hợp với `ACTION_MAIN` để tìm Activity có thể làm màn hình chính. Trong Bash, `$HOME` lại chỉ thư mục cá nhân. · [Bài 05](../05-boot/README.md)

### host

Trong các bài này, host là máy Linux dùng để dựng Android và chạy Cuttlefish. Lệnh `ls out/` đọc tệp trên host, còn `adb shell ls /product` đọc tệp trong máy khách. · [Bài 01](../01-phan-cung-bsp/README.md)

## I

### I/O

**Input/Output**

Hoạt động trao đổi dữ liệu với tệp, mạng hoặc thiết bị. Một luồng chờ đọc từ ổ lưu trữ có thể mất nhiều thời gian dù mức sử dụng CPU thấp. · [Bài 17](../17-debug/README.md)

### IBinder

Tham chiếu cho phép bên gọi gửi giao dịch tới một đối tượng Binder. Ví dụ, `IProbe.Stub.asInterface(binder)` tạo cách gọi có kiểu cụ thể từ tham chiếu này. · [Bài 08](../08-binder-aidl/README.md)

### ICarProperty

Giao diện Binder này khai báo các thao tác mà `CarPropertyManager` phía ứng dụng có thể yêu cầu `CarPropertyService` xử lý. Đây là một đoạn trong đường đi tới VHAL. · [Bài 19](../19-aaos-vhal/README.md)

### ID

**Identifier**

Giá trị dùng để nhận biết một đối tượng trong phạm vi xác định. Ví dụ, mã tài nguyên chỉ một chuỗi hoặc màu trong ứng dụng, còn mã thuộc tính xe chỉ loại thông tin cần đọc. · [Lab 4](../lab-04-rro/README.md)

### idmap

Android tạo dữ liệu ánh xạ để khi ứng dụng yêu cầu một tài nguyên, hệ thống biết phải lấy giá trị thay thế nào từ gói [RRO](#rro). · [Lab 4](../lab-04-rro/README.md)

### IHealth

Trong Android, `android.hardware.health.IHealth` cung cấp thông tin như trạng thái pin. Bài thiết kế MyBrand dùng tên ngắn tương tự cho ví dụ riêng. Hãy đọc cả tên gói để xác định giao diện. · [Bài 09](../09-hal-stable-aidl/README.md)

### image

Khi build AOSP, bạn cần chuyển từ mã nguồn và cấu hình trên máy tính sang dữ liệu mà thiết bị có thể dùng để khởi động và chạy Android. **Image là kết quả đã đóng gói của bước đó cho một phần của hệ thống**, thường nằm trong một file `.img`.

Ví dụ, `product.img` là một **partition image**. Nó đại diện cho **toàn bộ nội dung dự kiến của [product](#product) trong một bản Android cụ thể**. Bạn có thể tạo file này từ mã nguồn và cấu hình ngay trên máy tính, trước cả khi có thiết bị thật.

Giả sử bạn muốn mọi xe xuất xưởng đều có sẵn ứng dụng MyBrand. Bạn chọn [MyBrandPlatformInfo](#mybrandplatforminfo) cho sản phẩm và khai báo [product_specific](#product_specific). Với cấu hình có [partition](#partition) `product` riêng, bạn sẽ gặp bốn tên sau.

| Bạn gặp gì? | Nó đại diện cho điều gì? |
|---|---|
| `MyBrandPlatformInfo.apk` | Bản đã đóng gói của **một ứng dụng**. |
| `product.img` trên máy build | **Nội dung đã chuẩn bị cho cả `product`** ở lần build đó. Bên trong có thể có APK trên, nhiều APK khác, các file cấu hình và cách tổ chức chúng thành [filesystem](#filesystem). |
| `product` trên thiết bị | **Vùng lưu trữ** nhận nội dung đó. Trên Cuttlefish, đây có thể là một [logical partition](#logical-partition) trong [super](#super). |
| `/product` khi Android chạy | **Đường dẫn** để đọc các file sau khi Android [mount](#mount) filesystem. |

**Nếu bạn vừa sửa ứng dụng thì sao?** Giả sử `product.img` được tạo lúc 9 giờ, chứa MyBrand phiên bản 1. Lúc 10 giờ bạn biên dịch lại riêng APK thành phiên bản 2. File `product.img` lúc 9 giờ vẫn chứa phiên bản 1. Muốn bản Android xuất xưởng có sẵn phiên bản 2, bạn phải đưa APK mới vào lần tạo image tiếp theo và triển khai bản mới cho thiết bị. Đây là ý nghĩa của yêu cầu “build lại image” trong [Lab 3](../lab-03-platform-info/README.md).

Khi VM đã chạy, dùng `adb shell pm path --user current com.mybrand.platforminfo` để xem Android đang dùng APK từ `/product/` hay từ bản cài riêng trong `/data/app/`.

**Vì sao một bản Android có nhiều image?** Mỗi phần mềm đọc dữ liệu cho một mục đích khác nhau. `product.img` chứa filesystem để Android truy cập các file. `boot.img` chứa [kernel](#kernel) và thông tin mà [bootloader](#bootloader) cần để khởi động. `vbmeta.img` chứa dữ liệu để [AVB](#avb) kiểm tra tính toàn vẹn. Đuôi `.img` không quy định một định dạng chung cho cả ba.

**Tự kiểm tra ngay trong mã nguồn.** Trong [Makefile](../../build/make/core/Makefile), tìm `define build-productimage-target`. Đọc `$(TARGET_OUT_PRODUCT)` là thư mục đầu vào và `$(INSTALLED_PRODUCTIMAGE_TARGET)` là file đầu ra. Trong [fstab của Cuttlefish](../../device/google/cuttlefish/shared/config/fstab.in), tìm `product /product` để xem Android truy cập nội dung đó ở đâu khi chạy.

[Tài liệu Android về partitions](https://source.android.com/docs/core/architecture/partitions) · [Bài 07](../07-partition-image/README.md)

### implementation

Đoạn mã thực sự làm công việc mà giao diện đã khai báo. Ví dụ, `IProbe.aidl` định nghĩa hàm `serverPid()`, còn dịch vụ viết mã để trả về PID của mình. · [Bài 08](../08-binder-aidl/README.md)

### INFO_MAKE

Mã thuộc tính VHAL dùng để đọc tên hãng xe dưới dạng chuỗi. Giá trị áp dụng cho toàn xe, có mã khu vực bằng 0. Tên mẫu thiết bị Android lấy qua [Build.MODEL](#buildmodel) có thể khác. · [Bài 19](../19-aaos-vhal/README.md)

### init

Process đầu tiên trong không gian người dùng của Android, mang PID 1. Nó chuẩn bị các hệ thống tệp, đọc lệnh trong tệp `.rc` và khởi chạy các dịch vụ như Zygote. · [Bài 04](../04-art-system-services/README.md)

### init_boot

Một số thiết bị lưu [ramdisk](#ramdisk) chung trong partition `init_boot` riêng. File `init_boot.img` cung cấp các tệp cần dùng ở giai đoạn khởi động sớm. · [Bài 07](../07-partition-image/README.md)

### instance

Một giao diện HAL có thể có nhiều dịch vụ cùng triển khai. Trong `android.hardware.automotive.vehicle.IVehicle/default`, phần `default` là tên instance để bên gọi tìm đúng dịch vụ. · [Bài 10](../10-vintf/README.md)

### integration test

Kiểm tra các thành phần khi chúng làm việc cùng nhau. Ví dụ, yêu cầu ứng dụng đọc hãng xe qua CarService và xác nhận kết quả khớp dữ liệu VHAL mô phỏng. · [Bài 20](../20-testing-review/README.md)

### Intent

Đối tượng Android mô tả việc cần làm, dữ liệu kèm theo và có thể chỉ rõ thành phần nhận. Ví dụ, ứng dụng dùng Intent để mở màn hình hoặc kết nối với dịch vụ. · [Bài 00](../00-nhap-mon/README.md)

### intermediates

Các tệp đầu ra còn được dùng làm đầu vào cho bước khác. Mã Java sinh từ AIDL có thể nằm dưới `out/soong/.intermediates` trước khi được biên dịch vào ứng dụng. · [Bài 12](../12-soong-kati-ninja/README.md)

### interrupt

Tín hiệu yêu cầu bộ xử lý tạm chuyển sang xử lý một sự kiện. Ví dụ, thiết bị báo đã nhận dữ liệu để driver xử lý mà không phải liên tục hỏi thiết bị. · [Bài 02](../02-linux-kernel/README.md)

### ioctl

**Input/Output Control**

Chương trình truyền số mô tả tệp, mã thao tác và dữ liệu cần thiết cho nhân Linux. Ví dụ, thư viện Binder dùng `ioctl` với mã [BINDER_WRITE_READ](#binder_write_read). · [Bài 02](../02-linux-kernel/README.md)

### IPackageManager

Giao diện Binder này mô tả những lời gọi mà mã phía ứng dụng có thể chuyển đến dịch vụ quản lý gói trong hệ thống, như yêu cầu tra cứu thông tin ứng dụng đã cài. · [Bài 04](../04-art-system-services/README.md)

### IPC

**Inter-Process Communication**

Cách hai chương trình có không gian bộ nhớ riêng trao đổi dữ liệu và yêu cầu nhau làm việc. Binder là cơ chế IPC phổ biến trong Android. Linux còn có đường ống và socket. · [Bài 08](../08-binder-aidl/README.md)

### IProbe

Giao diện AIDL do bài MyBrand định nghĩa. Hàm `serverPid()` cho biết PID của bên thực thi, giúp kiểm chứng lời gọi có đi sang process khác hay không. · [Bài 08](../08-binder-aidl/README.md)

### ISA

**Instruction Set Architecture**

Đặc tả những lệnh máy, thanh ghi và thao tác mà CPU hỗ trợ. Ví dụ, `x86_64` và AArch64 dùng các tập lệnh khác nhau. [ABI](#abi) còn quy định cách các đoạn mã gọi nhau. · [Bài 01](../01-phan-cung-bsp/README.md)

### ISP

**Image Signal Processor**

Phần cứng xử lý dữ liệu thô từ cảm biến camera, chẳng hạn giảm nhiễu và cân bằng trắng, để tạo hình ảnh mà phần mềm có thể sử dụng. · [Bài 01](../01-phan-cung-bsp/README.md)

### IVehicle

Giao diện AIDL chuẩn mà dịch vụ VHAL triển khai. Phía Android dùng nó để hỏi xe hỗ trợ thuộc tính nào, đọc giá trị hoặc đăng ký nhận thay đổi. · [Bài 19](../19-aaos-vhal/README.md)

## J

### JAR

**Java Archive**

Gói dùng định dạng ZIP để tập hợp các lớp Java và tài nguyên. Ví dụ, một tệp `.jar` có thể cung cấp các lớp mà trình biên dịch cần khi kiểm tra mã ứng dụng. · [Lab 2](../lab-02-mybrand/README.md)

### JDK

**Java Development Kit**

Bộ công cụ này gồm trình biên dịch `javac`, chương trình chạy Java và nhiều công cụ khác. AOSP cung cấp sẵn các phiên bản JDK trong `prebuilts/jdk`. · [Lab 2](../lab-02-mybrand/README.md)

### JIT

**Just-In-Time**

ART theo dõi mã đang thực thi và có thể chuyển các phương thức được gọi thường xuyên thành mã máy để lần sau chạy nhanh hơn. So sánh với [AOT](#aot). · [Bài 04](../04-art-system-services/README.md)

### JSON

**JavaScript Object Notation**

Định dạng văn bản này tổ chức dữ liệu thành cặp tên và giá trị, danh sách hoặc đối tượng lồng nhau. Ví dụ, `{"make":"MyBrand"}` biểu diễn trường `make` có giá trị chuỗi `MyBrand`. · [Bài 10](../10-vintf/README.md)

## K

### Kati

Công cụ này đọc các quy tắc Make còn dùng trong AOSP và chuyển thành quy tắc cho [Ninja](#ninja) thực thi. Bạn gặp Kati khi lần theo cấu hình `.mk`. · [Bài 12](../12-soong-kati-ninja/README.md)

### kernel

Phần lõi quản lý CPU, bộ nhớ, thiết bị và quyền truy cập tài nguyên. Android dùng nhân Linux. Khi ứng dụng đọc một tệp, nhân kiểm tra quyền và phối hợp lấy dữ liệu. · [Bài 01](../01-phan-cung-bsp/README.md)

### kernel module

Khối mã có thể nạp vào nhân để bổ sung chức năng như điều khiển một thiết bị. Ví dụ, tệp driver `.ko` phải tương thích với nhân đang chạy. · [Bài 06](../06-treble-gki/README.md)

### KMI

**Kernel Module Interface**

Tập hợp hàm, ký hiệu và kiểu dữ liệu mà module đã biên dịch được phép dựa vào. GKI duy trì tính tương thích trong phạm vi KMI đã công bố cho từng nhánh được hỗ trợ. · [Bài 06](../06-treble-gki/README.md)

### KVM

**Kernel-based Virtual Machine**

Thành phần này của Linux cho phép chương trình trên máy chủ dùng hỗ trợ ảo hóa của CPU để chạy VM. Trên máy Linux, `/dev/kvm` là điểm truy cập thường dùng cho chức năng này. · [Lab 1](../lab-01-cuttlefish/README.md)

## L

### launch_cvd

Công cụ trên máy phát triển chuẩn bị cấu hình và khởi động thiết bị Android ảo từ bộ tệp hệ thống đã chọn. Cần có công cụ máy chủ và bộ image Android tương thích. · [Lab 1](../lab-01-cuttlefish/README.md)

### Launcher

Ứng dụng được Android chọn để hiển thị khi người dùng về màn hình chính. Nó thường cho phép xem và mở những ứng dụng khác. · [Bài 00](../00-nhap-mon/README.md)

### libbinder

Thư viện này cung cấp lớp và hàm C++ để tạo đối tượng Binder, gửi giao dịch và nhận lời gọi. Thư viện làm việc với driver Binder trong nhân Linux. · [Bài 02](../02-linux-kernel/README.md)

### libbinder_ndk

Thư viện này cung cấp giao diện nhị phân ổn định để mã C hoặc C++ sử dụng Binder. Phần mã do trình biên dịch AIDL sinh cho NDK dùng thư viện này để giao tiếp. · [Bài 09](../09-hal-stable-aidl/README.md)

### libcore

Thư mục mã nguồn chứa nhiều lớp Java cơ bản như chuỗi, tập hợp và xử lý tệp. Khi cần xem Android thực hiện một hàm của `java.util` ra sao, có thể bắt đầu từ `libcore`. · [Bài 11](../11-source-tree/README.md)

### libs

Trong module Java của Soong, `libs` đưa thư viện vào đường dẫn tìm lớp. Mã thư viện không tự nhập vào APK. Ví dụ, hệ thống xe cung cấp phần thực thi cho `android.car-stubs`. · [Bài 12](../12-soong-kati-ninja/README.md)

### lifecycle

Các trạng thái một thành phần trải qua và trình tự chuyển giữa chúng. Ví dụ, Activity có thể được tạo, hiển thị, tạm dừng rồi bị hủy. Android thông báo qua các hàm như `onCreate()` và `onPause()`. · [Bài 04](../04-art-system-services/README.md)

### Linux

Trong Android, Linux đảm nhiệm quản lý bộ nhớ, process và thiết bị. Trong cụm “máy Linux dùng để dựng Android”, Linux chỉ cả môi trường hệ điều hành trên máy phát triển. · [Bài 02](../02-linux-kernel/README.md)

### lmkd

**Low Memory Killer Daemon**

Process nền này theo dõi dấu hiệu thiếu bộ nhớ và có thể kết thúc process ít quan trọng để giải phóng RAM cho công việc ưu tiên hơn. Một ứng dụng nền vì thế có thể phải khởi tạo lại. · [Bài 03](../03-process-thread-memory/README.md)

### lock

Cơ chế giới hạn việc nhiều luồng cùng truy cập dữ liệu dùng chung. Nếu luồng giao diện phải chờ khóa mà luồng khác giữ quá lâu, người dùng có thể thấy màn hình bị đứng. · [Bài 03](../03-process-thread-memory/README.md)

### log

Các bản ghi sự kiện do chương trình hoặc hệ thống tạo ra. Thời gian, mã process và nhãn nguồn giúp xác định thành phần nào đã báo lỗi. · [Bài 01](../01-phan-cung-bsp/README.md)

### logcat

Công cụ này hiển thị các bản ghi từ bộ đệm nhật ký. Ví dụ, `adb logcat -d` in dữ liệu hiện có rồi thoát. Dùng thời điểm xảy ra lỗi để thu hẹp phạm vi đọc. · [Bài 05](../05-boot/README.md)

### logical partition

Vùng lưu trữ mà Android tạo bằng cách ánh xạ các dải khối bên trong vùng chứa như [super](#super). Dù các dải nằm cách nhau, hệ thống vẫn truy cập chúng như một thiết bị lưu trữ liên tục. · [Bài 07](../07-partition-image/README.md)

### lunch

Bạn chạy hàm này để chọn bản Android muốn build trong phiên shell hiện tại. Ví dụ, `lunch aosp_cf_x86_64_auto-bp2a-eng` chọn sản phẩm, cấu hình phát hành và biến thể. Lệnh tiếp theo như `m` mới thực hiện việc dựng. · [Bài 14](../14-product-lunch/README.md)

## M

### m (build)

Sau khi thiết lập môi trường và chọn sản phẩm, `m CarSettings` yêu cầu dựng module CarSettings cùng các phụ thuộc. Chạy `m` không kèm tên sẽ yêu cầu đích mặc định của sản phẩm. · [Bài 00](../00-nhap-mon/README.md)

### MAC

**Mandatory Access Control**

Hệ thống áp dụng chính sách tập trung lên các thao tác truy cập. Ví dụ, dù quyền tệp Linux cho phép đọc, SELinux vẫn có thể chặn process nếu miền của nó thiếu quyền tương ứng. · [Bài 16](../16-selinux/README.md)

### MainActivity

Trong MyBrand, lớp này chuẩn bị màn hình và kết nối với dịch vụ. Tên `MainActivity` là quy ước đặt tên. Khai báo trong `AndroidManifest.xml` quyết định màn hình nào được mở. · [Bài 00](../00-nhap-mon/README.md)

### Mainline

Android tách một số thành phần nền tảng thành các gói APK hoặc APEX có thể cập nhật riêng. Nhờ đó có thể sửa một thành phần mà không cần phát hành lại toàn bộ hệ điều hành. · [Bài 18](../18-avb-ota-apex/README.md)

### Make

Công cụ này dùng quy tắc mô tả cần tạo tệp nào, từ đầu vào nào và bằng lệnh nào. Nhiều tệp `.mk` trong AOSP dùng cú pháp Make và được [Kati](#kati) xử lý. · [Bài 12](../12-soong-kati-ninja/README.md)

### manifest

Tên chung cho tệp mô tả những gì một thành phần công bố. Repo manifest liệt kê kho mã và phiên bản. `AndroidManifest.xml` khai báo thành phần ứng dụng. VINTF manifest liệt kê các giao diện mà hệ thống hoặc thiết bị cung cấp. · [Bài 04](../04-art-system-services/README.md)

### MediaCodec

Lớp API Android cho phép ứng dụng sử dụng [codec](#codec) phần cứng hoặc phần mềm. Khi phát video, ứng dụng có thể đưa dữ liệu đã nén vào bộ giải mã và yêu cầu xuất khung hình ra một `Surface`. · [MediaCodec.java](../../frameworks/base/media/java/android/media/MediaCodec.java)

### memory leak

Chương trình tiếp tục giữ bộ nhớ dù công việc cần đến nó đã kết thúc. Ví dụ, một đối tượng sống lâu giữ tham chiếu đến nhiều Activity đã đóng, khiến bộ thu gom không thể thu hồi chúng. · [Bài 03](../03-process-thread-memory/README.md)

### merge

Trong Virtual A/B, sau khi bản mới khởi động thành công, hệ thống đưa các khối đã thay đổi từ vùng lưu tạm vào partition cơ sở. Sau khi hợp nhất, vùng tạm có thể được giải phóng. · [Bài 18](../18-avb-ota-apex/README.md)

### metadata

Thông tin dùng để mô tả hoặc tìm dữ liệu chính. Ví dụ, trong `super`, bảng siêu dữ liệu chỉ ra các khối lưu trữ nào thuộc về partition `product`. · [Bài 07](../07-partition-image/README.md)

### MiB

**Mebibyte**

1 MiB bằng 1.048.576 byte hoặc 1.024 KiB. Ví dụ, 512 MiB là nửa GiB. Các đơn vị nhị phân thường dùng khi tính kích thước bộ nhớ và partition. · [Bài 03](../03-process-thread-memory/README.md)

### module

Đơn vị có tên riêng được khai báo để tạo hoặc cài một thành phần như ứng dụng, thư viện, tệp cấu hình. Ví dụ, module `MyBrandPlatformInfo` tạo ra tệp APK của ứng dụng mẫu. · [Bài 00](../00-nhap-mon/README.md)

### mount

Khi Android mount [filesystem](#filesystem) của `product` tại `/product`, Linux bắt đầu chuyển các yêu cầu đọc bên dưới đường dẫn đó đến filesystem vừa chọn. Vì vậy, bạn thấy các file xuất hiện dưới `/product` mà không cần sao chép từng file vào thư mục này mỗi lần khởi động. · [Bài 05](../05-boot/README.md)

### mount point

Đây là **đường dẫn mà chương trình dùng để truy cập một filesystem sau khi [mount](#mount)**. Trong dòng `product /product erofs ro` của [fstab](#fstab), cột đầu chỉ nguồn dữ liệu `product`, cột thứ hai chỉ mount point `/product`. Hai tên có thể khác nhau. Ví dụ, Android thường mount `userdata` tại `/data`. · [Bài 07](../07-partition-image/README.md)

### MVP

**Minimum Viable Product**

Phiên bản nhỏ nhất có đủ chức năng để kiểm nghiệm một nhu cầu thực tế. Ví dụ, ứng dụng đầu tiên chỉ cần đọc và hiển thị hãng xe để kiểm chứng đường đi dữ liệu. · [Bài 20](../20-testing-review/README.md)

### MyBrand

Đây là tên hãng giả định trong các bài lab, dùng để nhóm các tệp tùy biến do người học tạo. Đường dẫn `vendor/mybrand` trong bài mô tả vị trí dự kiến sau khi tạo mẫu. · [Lab 2](../lab-02-mybrand/README.md)

### MyBrandPlatformInfo

Ứng dụng mẫu cho phép quan sát dữ liệu thiết bị, so sánh mã process và thử đọc thuộc tính xe. Xem [khai báo dựng ứng dụng](../lab-02-mybrand/mau/PlatformInfo/Android.bp.in). · [Lab 2](../lab-02-mybrand/README.md)

### MyBrandThemeOverlay

Gói tài nguyên mẫu thay đổi một số giá trị giao diện của MyBrandPlatformInfo khi được Android cho phép và kích hoạt. Xem [RRO](#rro). · [Lab 2](../lab-02-mybrand/README.md)

## N

### NameNotFoundException

PackageManager có thể báo lỗi này khi tên gói sai, gói chưa cài cho người dùng đang xét hoặc ứng dụng gọi không được phép nhìn thấy gói đó. · [Bài 04](../04-art-system-services/README.md)

### namespace

Phạm vi dùng để phân biệt các tên giống nhau. Trong Soong, các module thuộc không gian tên khác nhau có thể trùng tên ngắn. Dạng `//đường_dẫn:tên` chỉ rõ module cần dùng. · [Bài 13](../13-bp-mk/README.md)

### native

Trong Android, native thường chỉ phần được biên dịch từ C hoặc C++ thành mã máy, như thư viện `.so`. Tệp này phải phù hợp với ABI của process sử dụng nó. · [Bài 01](../01-phan-cung-bsp/README.md)

### Native Bridge

Android có thể phối hợp với bộ dịch mã để nạp và chạy thư viện ứng dụng được biên dịch cho kiến trúc CPU khác. Khả năng này phụ thuộc bản hệ thống cụ thể. · [Bài 01](../01-phan-cung-bsp/README.md)

### NDK

**Native Development Kit**

Bộ công cụ này cung cấp trình biên dịch, tệp tiêu đề và giao diện thư viện để viết một phần ứng dụng bằng C hoặc C++. Từ NDK trong AIDL cũng chỉ cách sinh mã sử dụng `libbinder_ndk`. · [Bài 09](../09-hal-stable-aidl/README.md)

### neverallow

Khi kiểm tra chính sách SELinux, công cụ dùng quy tắc này để phát hiện quy tắc cho phép trái với giới hạn bảo mật đã đặt ra. Nếu một quy tắc `allow` vi phạm `neverallow`, bước kiểm tra chính sách có thể làm quá trình dựng thất bại. · [Bài 16](../16-selinux/README.md)

### Ninja

Công cụ này đọc các quy tắc đã sinh, xác định đầu ra nào cần tạo lại rồi chạy lệnh theo thứ tự phụ thuộc. Trong AOSP, quy tắc chủ yếu đến từ Soong và Kati. · [Bài 12](../12-soong-kati-ninja/README.md)

## O

### ODM

**Original Design Manufacturer**

Đơn vị thiết kế và sản xuất thiết bị theo yêu cầu của thương hiệu khác. Trong Android, partition `odm` có thể chứa tùy biến riêng của một thiết kế bo mạch. · [Bài 07](../07-partition-image/README.md)

### OEM

**Original Equipment Manufacturer**

Trong ngữ cảnh Android Automotive, thường chỉ hãng xe chịu trách nhiệm cho sản phẩm hoàn chỉnh, lựa chọn tính năng và tích hợp phần mềm từ nhiều nhà cung cấp. · [Bài 07](../07-partition-image/README.md)

### oneway

Với lời gọi qua process khác, bên gửi tiếp tục sau khi chuyển yêu cầu cho Binder mà không chờ hàm bên nhận thực thi xong. Lời gọi cục bộ trong cùng process vẫn có thể chạy đồng bộ. · [Bài 08](../08-binder-aidl/README.md)

### OOM

**Out of Memory**

Một yêu cầu cấp phát có thể thất bại do vượt giới hạn bộ nhớ của ứng dụng hoặc do hệ thống cạn tài nguyên. Cần phân biệt ngoại lệ Java `OutOfMemoryError` với việc process bị hệ thống kết thúc. · [Bài 17](../17-debug/README.md)

### OS

**Operating System**

Phần mềm quản lý phần cứng và cung cấp môi trường cho ứng dụng hoạt động. Android dùng nhân Linux cùng các thư viện và dịch vụ riêng để quản lý thiết bị. · [Bài 00](../00-nhap-mon/README.md)

### OTA

**Over-The-Air**

Thiết bị tải gói cập nhật và áp dụng lên hệ thống. Gói có thể chứa đủ dữ liệu cho bản mới hoặc chỉ chứa phần cần thay đổi từ một phiên bản xác định. · [Bài 18](../18-avb-ota-apex/README.md)

### OUT_DIR

Biến cho phép chọn nơi lưu tệp trung gian và đầu ra. Khi dùng cấu hình mặc định của bài học, thư mục này là `out` dưới gốc cây AOSP. · [Lab 2](../lab-02-mybrand/README.md)

### overlay

Tập giá trị dùng để thay đổi tài nguyên gốc, ví dụ màu hoặc chuỗi chữ. Có overlay được áp dụng lúc dựng hệ thống và overlay như [RRO](#rro) được Android quản lý khi chạy. · [Lab 4](../lab-04-rro/README.md)

### overlayable

Khai báo `<overlayable>` trong ứng dụng đích đặt tên nhóm, liệt kê tài nguyên và chính sách cho phép thay thế. Trong bài MyBrand, nhóm này có tên `Dashboard`. · [Lab 4](../lab-04-rro/README.md)

### override

Trong Soong, thuộc tính `overrides` có thể loại module khác khỏi danh sách cài mặc định khi cả hai cùng được chọn. Ví dụ, CarSettings khai báo thay thế Settings cho cấu hình xe. · [Bài 00](../00-nhap-mon/README.md)

## P

### package

Đơn vị mà Android quản lý khi cài đặt, cập nhật và cấp quyền. Tên gói `com.android.car.settings` nhận diện ứng dụng trên thiết bị. Trong mã Java, `package` còn chỉ không gian tên của các lớp. · [Bài 00](../00-nhap-mon/README.md)

### Package Manager

Chức năng hệ thống theo dõi gói nào đã cài, phiên bản, thành phần và trạng thái theo từng người dùng. Ứng dụng tra cứu qua lớp `PackageManager`, còn người dùng dòng lệnh có thể dùng [pm](#pm). · [Bài 00](../00-nhap-mon/README.md)

### package visibility

Android giới hạn những gói mà một ứng dụng được phép tra cứu. Vì thế, kết quả liệt kê từ ứng dụng có thể ít hơn danh sách mà bạn thấy bằng ADB. · [Bài 04](../04-art-system-services/README.md)

### page cache

Linux giữ các phần dữ liệu đã đọc trong RAM để giảm truy cập ổ lưu trữ. Khi cần chỗ trống, nhân có thể loại những trang chưa bị sửa vì có thể đọc lại chúng từ tệp. · [Bài 02](../02-linux-kernel/README.md)

### Parcel

Đối tượng chứa tham số, kết quả và tham chiếu cần truyền trong một Binder transaction. Phía gửi ghi dữ liệu theo quy ước, phía nhận đọc lại theo cùng quy ước. · [Bài 08](../08-binder-aidl/README.md)

### parcelable

Trong AIDL, bạn có thể định nghĩa một cấu trúc gồm nhiều trường để truyền qua Binder. Ví dụ, một yêu cầu đọc dữ liệu xe chứa mã yêu cầu và thông tin thuộc tính cần đọc. · [Bài 09](../09-hal-stable-aidl/README.md)

### partition

Một partition là **phần dung lượng lưu trữ mà thiết bị dành cho một mục đích cụ thể**. Ví dụ, `product` chứa các thành phần tùy biến của sản phẩm, còn `userdata` lưu dữ liệu thay đổi khi sử dụng máy. Khi bạn ghi [image](#image) mới vào `product`, tên partition vẫn là `product` nhưng các file bên trong có thể đã thay đổi. · [Bài 07](../07-partition-image/README.md)

### payload

Trong gói OTA dùng A/B, `payload.bin` chứa thông tin về các thao tác cần áp dụng và dữ liệu để tạo phiên bản mới của những partition được cập nhật. · [Bài 18](../18-avb-ota-apex/README.md)

### PCB

**Printed Circuit Board**

Tấm nền có các đường dẫn điện nối linh kiện. Khi lắp bộ xử lý, bộ nhớ và cổng kết nối lên PCB, nhà sản xuất tạo ra bo mạch hoàn chỉnh. · [Bài 01](../01-phan-cung-bsp/README.md)

### PID

**Process Identifier**

Số mà Linux cấp cho một process đang tồn tại. Dùng PID để đối chiếu nhật ký và số liệu bộ nhớ. Mở lại ứng dụng sau khi process cũ kết thúc có thể cho PID khác. · [Bài 00](../00-nhap-mon/README.md)

### pidof

Ví dụ, `adb shell pidof system_server` in PID của process dịch vụ hệ thống đang chạy. Một tên có thể khớp nhiều process hoặc không khớp process nào. · [Bài 03](../03-process-thread-memory/README.md)

### pin

Ghi lại phiên bản chính xác cần lấy thay vì luôn lấy đầu nhánh đang thay đổi. Với AOSP, một bản khai Repo cố định mã commit cho từng kho giúp tái tạo cây mã. · [Bài 11](../11-source-tree/README.md)

### platform key

Khóa mật mã dùng để ký một số gói hệ thống. Android có thể so sánh danh tính ký khi xét quyền yêu cầu cùng chữ ký. Việc ký gói và việc đặt gói trong [priv-app](#priv-app) là hai điều kiện riêng. · [Lab 3](../lab-03-platform-info/README.md)

### pm

**Package Manager**

Dùng lệnh này để truy vấn và thao tác với trình quản lý gói Android. Ví dụ, `adb shell pm path com.android.car.settings` hiển thị đường dẫn APK của gói nếu tìm thấy. · [Bài 00](../00-nhap-mon/README.md)

### policy

Tập quy tắc xác định ai được thực hiện thao tác nào lên tài nguyên nào. Ví dụ, một quy tắc SELinux có thể cho một miền process đọc tệp cấu hình có kiểu xác định. · [Bài 16](../16-selinux/README.md)

### prebuilt

Tệp có sẵn để hệ thống sử dụng trực tiếp thay vì biên dịch lại từ mã nguồn trong lần dựng hiện tại. Ví dụ, AOSP cung cấp sẵn một số trình biên dịch cho máy phát triển. · [Bài 01](../01-phan-cung-bsp/README.md)

### prebuilt_etc

Loại module Soong đưa một tệp, chẳng hạn tệp XML, vào thư mục `etc` của partition thích hợp. Các thuộc tính của module quyết định tên và vị trí cài. · [Bài 13](../13-bp-mk/README.md)

### preload

Đưa dữ liệu hoặc lớp thường dùng vào bộ nhớ trước thời điểm ứng dụng cần. Zygote nạp trước nhiều lớp để các process con có thể chia sẻ một phần bộ nhớ đó. · [Bài 04](../04-art-system-services/README.md)

### priv-app

Ví dụ, `/product/priv-app` chứa ứng dụng cài sẵn thuộc nhóm đặc quyền. Để nhận một quyền cụ thể, ứng dụng vẫn phải khai báo và đáp ứng các điều kiện như [allowlist](#allowlist). · [Lab 3](../lab-03-platform-info/README.md)

### ProbeService

Thành phần chạy trong process có hậu tố `:probe` và triển khai [IProbe](#iprobe). So sánh PID mà dịch vụ trả về với PID của màn hình để kiểm chứng giao tiếp liên process. · [Bài 08](../08-binder-aidl/README.md)

### process

Khi chạy một chương trình, hệ điều hành tạo môi trường thực thi có không gian địa chỉ và tài nguyên riêng. Mỗi môi trường như vậy là một process. Một ứng dụng có thể có nhiều process. Trong MyBrand, màn hình và ProbeService chạy ở hai process có PID riêng. · [Bài 03](../03-process-thread-memory/README.md)

### product

Trong lệnh [lunch](#lunch), product trả lời câu hỏi “Bạn muốn build Android cho sản phẩm nào?”. Trong tên `product.img`, `product` là [partition](#partition) chứa phần tùy biến của sản phẩm đó, chẳng hạn ứng dụng của hãng xe. [Image](#image) này chỉ chứa phần dành cho `product`. Cả bản Android còn có các thành phần khác như `boot` và `system`. · [Bài 00](../00-nhap-mon/README.md)

### PRODUCT_DEVICE

Bạn đặt biến này trong cấu hình sản phẩm để hệ thống biết phải dùng cấu hình của thiết bị nào. Ví dụ, sản phẩm xe ảo trong bài dùng `vsoc_x86_64_only` làm tên thiết bị. · [Bài 14](../14-product-lunch/README.md)

### PRODUCT_MODEL

Chuỗi mô tả mẫu máy trong cấu hình sản phẩm. Giá trị này góp phần xác định tên thiết bị mà ứng dụng đọc qua [Build.MODEL](#buildmodel). · [Bài 14](../14-product-lunch/README.md)

### PRODUCT_NAME

Tên khai báo bên trong cấu hình sản phẩm Android. Trong cây này, tên đăng ký cho `lunch` có thể là tên thay thế, nên cần xem cả `AndroidProducts.mk`. · [Bài 14](../14-product-lunch/README.md)

### PRODUCT_PACKAGES

Biến Make xác định các thành phần cần đưa vào bản Android. Ví dụ, `PRODUCT_PACKAGES += MyBrandPlatformInfo` thêm ứng dụng mẫu vào danh sách. Vị trí cài do khai báo module và cấu hình partition quyết định. · [Bài 12](../12-soong-kati-ninja/README.md)

### product_specific

Trong Soong, `product_specific: true` yêu cầu cài module thuộc phần tùy biến sản phẩm. Nếu có partition riêng, tệp sẽ thuộc nội dung `product.img` khi module được chọn để cài. · [Bài 07](../07-partition-image/README.md)

### project

Một mục `<project>` trong bản khai Repo chỉ một kho Git, nơi đặt mã nguồn và phiên bản cần lấy. Ví dụ, `frameworks/base` là một phần của cây AOSP được quản lý riêng. · [Bài 11](../11-source-tree/README.md)

### property

Trong Android, thuộc tính hệ thống là cặp tên và giá trị như `ro.product.model` đọc bằng [getprop](#getprop). Trong VHAL, thuộc tính xe có mã, kiểu dữ liệu, vùng áp dụng và quyền truy cập riêng, chẳng hạn [INFO_MAKE](#info_make). · [Bài 06](../06-treble-gki/README.md)

### PropertyHalService

Trong CarService, lớp này chuyển đổi dữ liệu giữa cách biểu diễn của API xe và của VHAL, rồi phối hợp với [VehicleHal](#vehiclehal) để đọc hoặc ghi giá trị. · [Bài 19](../19-aaos-vhal/README.md)

### Proxy

Khi dịch vụ nằm ở process khác, mã ứng dụng gọi phương thức trên Proxy. Proxy đóng gói đối số vào [Parcel](#parcel), gửi Binder transaction và xử lý phản hồi nếu có. · [Bài 08](../08-binder-aidl/README.md)

### ps

**Process Status**

Ví dụ, `adb shell ps -A` hiển thị process Android mà lệnh có thể quan sát, gồm thông tin như tên và PID. Dùng kết quả để xác định đúng process cần theo dõi. · [Bài 03](../03-process-thread-memory/README.md)

### PSI

**Pressure Stall Information**

Linux đo khoảng thời gian công việc phải chờ CPU, bộ nhớ hoặc vào ra dữ liệu. Ví dụ, `/proc/pressure/memory` phản ánh mức độ thiếu bộ nhớ đang cản trở công việc. · [Bài 03](../03-process-thread-memory/README.md)

### PSS

**Proportional Set Size**

Tính toàn bộ phần riêng và chia mỗi trang dùng chung cho số process cùng sử dụng. Với 6 MiB riêng và 8 MiB dùng chung với một process khác, PSS là 6 + 8/2 = 10 MiB. So sánh [RSS](#rss) và [USS](#uss). · [Các chỉ số bộ nhớ](https://developer.android.com/topic/performance/memory/guide/concepts) · [Bài 03](../03-process-thread-memory/README.md)

## R

### RAM

**Random Access Memory**

Bộ nhớ làm việc tốc độ cao chứa mã và dữ liệu đang dùng. Ví dụ, APK nằm trên thiết bị lưu trữ, còn các trang mã của ứng dụng có thể được nạp vào RAM khi chạy. · [Bài 01](../01-phan-cung-bsp/README.md)

### ramdisk

Trong quá trình khởi động Android, nhân giải nén các tệp cần thiết vào bộ nhớ để chạy những bước đầu, như khởi động `init` và chuẩn bị gắn partition. · [Bài 07](../07-partition-image/README.md)

### rc

Tệp mang đuôi `.rc` mô tả dịch vụ và hành động mà [init](#init) quản lý. Khối `service` khai báo chương trình cần chạy, còn khối `on` nêu điều kiện kích hoạt nhóm lệnh. · [Bài 05](../05-boot/README.md)

### recovery

Môi trường khởi động phục vụ bảo trì, áp dụng cập nhật hoặc khôi phục thiết bị khi cần. Tùy thiết kế, dữ liệu khởi động môi trường này có thể nằm trong partition riêng hoặc được đóng gói cùng thành phần khởi động khác. · [Bài 15](../15-bring-up/README.md)

### reference

Bản có nguồn gốc và trạng thái đã biết để làm mốc so sánh. Ví dụ, cùng một bo mạch chạy được bản Android do nhà cung cấp giao nhưng lỗi với bản tự dựng sẽ giúp thu hẹp phạm vi điều tra. · [Bài 01](../01-phan-cung-bsp/README.md)

### release config

Tập thiết lập và cờ tính năng áp dụng khi dựng một phiên bản Android. Trong tên `aosp_cf_x86_64_auto-bp2a-eng`, phần `bp2a` chọn cấu hình phát hành. · [Bài 14](../14-product-lunch/README.md)

### Repo

Công cụ này dùng bản khai XML để lấy và đồng bộ nhiều dự án vào một cây AOSP. Ví dụ, `repo status` tổng hợp thay đổi từ các kho con. · [Bài 11](../11-source-tree/README.md)

### requestId

Giá trị để ghép kết quả với yêu cầu đã gửi. Nếu yêu cầu số 12 hoàn tất trước số 11, bên gọi vẫn gán đúng dữ liệu nhờ mã này. · [Bài 09](../09-hal-stable-aidl/README.md)

### reset

Trong chuỗi khởi động, tín hiệu reset đưa bộ xử lý về trạng thái bắt đầu thực thi. Thao tác xóa dữ liệu người dùng để khôi phục cài đặt gốc gọi là `factory reset`. · [Bài 05](../05-boot/README.md)

### resident

Trang bộ nhớ đang thực sự có mặt trong bộ nhớ vật lý. Một process có thể dành vùng địa chỉ rất lớn nhưng mới chỉ có một phần nhỏ thường trú trong RAM. · [Bài 03](../03-process-thread-memory/README.md)

### resource

Dữ liệu như chuỗi chữ, màu, hình và bố cục mà Android quản lý theo tên và mã định danh. Ứng dụng có thể dùng cùng tên tài nguyên nhưng nhận chuỗi khác nhau tùy ngôn ngữ. · [Lab 4](../lab-04-rro/README.md)

### resourcesMap

Trong khai báo overlay, `android:resourcesMap="@xml/overlays"` yêu cầu Android đọc tệp XML để biết tài nguyên nào của ứng dụng đích nhận giá trị thay thế nào. · [Lab 4](../lab-04-rro/README.md)

### revision

Trong Git, revision có thể chỉ một commit, thẻ hoặc nhánh. Trên bo mạch, revision thường là số lần sửa thiết kế, có thể làm thay đổi linh kiện hoặc cách đấu nối. · [Bài 01](../01-phan-cung-bsp/README.md)

### rg

**ripgrep**

Ví dụ, `rg -n 'class SystemServer' frameworks/base/services` tìm các dòng khớp, in đường dẫn và số dòng để bạn mở đúng chỗ. · [Bài 00](../00-nhap-mon/README.md)

### rollback index

Giá trị phiên bản dùng trong quy trình khởi động đã xác minh. Nếu chỉ số của bản định nạp thấp hơn mốc tin cậy đã lưu cho vị trí tương ứng, thiết bị có thể từ chối khởi động bản đó. · [Bài 18](../18-avb-ota-apex/README.md)

### ROM

**Read-Only Memory**

Loại bộ nhớ giữ dữ liệu khi mất nguồn và thường chứa mã cố định, như [Boot ROM](#boot-rom). Trong cộng đồng Android, “bản ROM” còn là cách gọi thông dụng cho một bản hệ điều hành có thể cài lên thiết bị. · [Bài 01](../01-phan-cung-bsp/README.md)

### root

Trong hướng dẫn dựng Android, gốc cây mã là thư mục chứa `build/envsetup.sh`. Trong Linux, `/` là gốc hệ thống tệp. Trong phân quyền, root là tài khoản có UID 0 và vẫn có thể chịu ràng buộc SELinux. · [Bài 00](../00-nhap-mon/README.md)

### RPC

**Remote Procedure Call**

Cách yêu cầu chương trình khác thực hiện một hàm bằng cách truyền tên hoặc mã thao tác và các đối số. Hai bên có thể ở hai process hoặc hai máy khác nhau. [gRPC](#grpc) là một công nghệ thực hiện RPC. · [Bài 19](../19-aaos-vhal/README.md)

### RRO

**Runtime Resource Overlay**

Gói riêng cung cấp giá trị thay thế cho tài nguyên của ứng dụng đích. Ví dụ, kích hoạt MyBrandThemeOverlay có thể đổi giao diện MyBrandPlatformInfo mà vẫn dùng mã ứng dụng cũ. · [Lab 4](../lab-04-rro/README.md)

### RSS

**Resident Set Size**

Tính toàn bộ trang RAM mà process đang sử dụng, kể cả trang dùng chung. Với 6 MiB riêng và 8 MiB dùng chung, RSS là 14 MiB. Cộng RSS của nhiều process có thể đếm trùng. Xem [PSS](#pss) và [USS](#uss). · [Bài 03](../03-process-thread-memory/README.md)

### runnable

Luồng đã có thể chạy và đang chờ được cấp CPU. Khi đọc trạng thái `R` của Linux, cần lưu ý ký hiệu này bao gồm cả luồng đang chạy và luồng sẵn sàng chạy. · [Bài 02](../02-linux-kernel/README.md)

### runtime

Trong cụm “runtime error”, lỗi phát sinh lúc chương trình đang chạy. Trong Android Runtime, từ này chỉ phần mềm cung cấp môi trường thực thi cho mã ứng dụng. · [Bài 17](../17-debug/README.md)

## S

### scheduler

Thành phần của nhân Linux chọn luồng nào được chạy trên lõi CPU nào và trong khoảng thời gian nào. Một luồng sẵn sàng vẫn có thể phải đợi vì luồng khác đang sử dụng CPU. · [Bài 02](../02-linux-kernel/README.md)

### script

Tệp chứa chuỗi lệnh được trình thông dịch thực hiện. Ví dụ, Bash đọc `build/envsetup.sh` để thiết lập các hàm hỗ trợ dựng Android. · [Lab 2](../lab-02-mybrand/README.md)

### SDK

**Software Development Kit**

Android SDK cung cấp các công cụ và thư viện khai báo API để phát triển, biên dịch, kiểm thử ứng dụng. Mức SDK xác định tập API mà một phiên bản nền tảng cung cấp. · [Lab 4](../lab-04-rro/README.md)

### Secure Boot

Cơ chế khởi động an toàn dùng phần cứng làm điểm tin cậy ban đầu. Trên nhiều thiết bị, [Boot ROM](#boot-rom) kiểm tra chữ ký của [bootloader](#bootloader) giai đoạn đầu trước khi cho phép mã đó chạy. Mỗi giai đoạn tiếp theo có thể xác minh mã sắp nhận quyền điều khiển. Trên Android, bootloader có thể dùng [AVB](#avb) để tiếp tục xác minh các phân vùng Android. · [Bài 18](../18-avb-ota-apex/README.md)

### SecurityException

Lỗi Java báo một thao tác vi phạm yêu cầu bảo mật. Ví dụ, ứng dụng gọi API xe khi chưa có quyền cần thiết. Đọc thông báo ngoại lệ để xác định lời gọi và quyền bị thiếu. · [Bài 16](../16-selinux/README.md)

### SELinux

**Security-Enhanced Linux**

Linux dùng SELinux để gắn nhãn cho process và tài nguyên rồi xét thao tác theo chính sách. Ví dụ, chỉ những miền phù hợp mới được truy cập một tệp thiết bị nhất định. Tra [AVC](#avc) để đọc bản ghi từ chối. · [Bài 16](../16-selinux/README.md)

### serial

Khi đọc nhật ký khởi động, serial thường chỉ kênh truyền từng bit qua cổng nối tiếp như UART. Trong `adb -s SERIAL`, nó là chuỗi nhận diện thiết bị cần chọn. · [Bài 15](../15-bring-up/README.md)

### server

Thành phần nhận yêu cầu, thực hiện thao tác và trả kết quả nếu cần. Trong ví dụ Binder, process chạy ProbeService là bên xử lý yêu cầu lấy PID. · [Bài 02](../02-linux-kernel/README.md)

### Service

Thành phần Android không có giao diện người dùng riêng, có thể được khởi chạy hoặc cho phép thành phần khác kết nối. Theo mặc định, mã Service chạy trên luồng chính của process chứa nó. Tác vụ dài cần cơ chế xử lý riêng. · [Bài 04](../04-art-system-services/README.md)

### Service Manager

Dịch vụ này duy trì ánh xạ từ tên dịch vụ đến tham chiếu Binder. Bên cung cấp đăng ký tên, bên sử dụng tra tên để lấy đối tượng giao tiếp. Trên Android có thể xem nhiều tên đã đăng ký bằng `adb shell service list`. · [Bài 08](../08-binder-aidl/README.md)

### ServiceConnection

Ứng dụng triển khai các hàm để Android thông báo khi kết nối được thiết lập hoặc bị mất ngoài dự kiến. Hàm `onServiceConnected()` nhận tham chiếu [IBinder](#ibinder). · [Bài 08](../08-binder-aidl/README.md)

### Settings

Trong ngữ cảnh dựng AOSP, `Settings` là tên module ứng dụng cài đặt thông thường. Cấu hình ô tô có thể chọn [CarSettings](#carsettings) thay cho module này. · [Bài 00](../00-nhap-mon/README.md)

### SHA

**Secure Hash Algorithm**

Các thuật toán trong họ SHA biến dữ liệu đầu vào thành một giá trị có độ dài cố định theo thuật toán. Trong bài Git, “ghi lại SHA” nghĩa là giữ mã định danh commit để người khác tìm đúng trạng thái mã nguồn. · [Bài 11](../11-source-tree/README.md)

### shared_libs

Thuộc tính Soong cho biết chương trình C/C++ cần các thư viện dùng chung nào. Mã thư viện thường nằm trong tệp `.so` riêng mà bộ nạp phải tìm được khi chạy. · [Bài 12](../12-soong-kati-ninja/README.md)

### shell

Chương trình nhận lệnh văn bản và tổ chức thực thi chúng. Trong `adb shell ls /product`, ADB liên lạc với thiết bị để thực hiện lệnh liệt kê thư mục trên Android. · [Bài 02](../02-linux-kernel/README.md)

### snapshot

Một snapshot cho phép đọc dữ liệu theo trạng thái của nó tại một thời điểm xác định. Package Manager có thể đọc một trạng thái nhất quán trong lúc dữ liệu gốc thay đổi. Với [Virtual A/B](#virtual-ab), snapshot kết hợp dữ liệu nền và các khối thay đổi để cung cấp một phiên bản partition. · [Bài 04](../04-art-system-services/README.md)

### SoC

**System on Chip**

Vi mạch tích hợp nhiều khối chức năng như CPU, GPU và bộ điều khiển bộ nhớ. Hai thiết bị cùng kiến trúc CPU nhưng khác SoC có thể cần các driver khác nhau. · [Bài 01](../01-phan-cung-bsp/README.md)

### Soong

Hệ thống build này đọc khai báo trong [Android.bp](#androidbp), xác định phụ thuộc, tạo biến thể và sinh quy tắc cho [Ninja](#ninja). Ví dụ, Soong biết cần xử lý tệp AIDL trước khi biên dịch phần Java gọi giao diện đó. · [Hệ thống dựng Android](https://source.android.com/docs/setup/build) · [Bài 00](../00-nhap-mon/README.md)

### source tree

Toàn bộ tệp nguồn và cấu hình được sắp xếp thành thư mục. Trong AOSP, `frameworks/` chứa nhiều thành phần nền tảng, `device/` chứa cấu hình thiết bị và `packages/` chứa nhiều ứng dụng, module. · [Bài 00](../00-nhap-mon/README.md)

### Stable AIDL

Cách quản lý phiên bản giao diện AIDL này cho phép hai phía được cập nhật độc lập trong phạm vi thay đổi tương thích. Công cụ lưu phiên bản giao diện đã chốt và kiểm tra thay đổi mới, ví dụ phát hiện việc xóa một phương thức đã công bố. · [Bài 09](../09-hal-stable-aidl/README.md)

### stack

Mỗi luồng có vùng lưu thông tin về các lần gọi hàm chưa hoàn tất. Khi xảy ra ngoại lệ, bản liệt kê ngăn xếp giúp lần ngược từ nơi phát sinh lỗi về các hàm đã gọi nó. · [Bài 03](../03-process-thread-memory/README.md)

### static_libs

Trong Soong, phần mã hoặc lớp cần dùng từ thư viện được kết hợp vào kết quả dựng của module sử dụng nó. Với Java, so sánh với [libs](#libs), vốn cung cấp lớp khi biên dịch. · [Bài 12](../12-soong-kati-ninja/README.md)

### Stub

Trong Java, trình biên dịch AIDL sinh lớp Stub giải mã yêu cầu và chuyển nó đến phương thức do dịch vụ thực thi. Ở phía gọi, `Stub.asInterface()` lấy giao diện cục bộ hoặc [Proxy](#proxy) cho dịch vụ từ xa. · [Bài 08](../08-binder-aidl/README.md)

### super

Giả sử bản cập nhật làm `product` lớn hơn, còn `system` nhỏ đi. Nếu hai [logical partition](#logical-partition) này dùng chung một vùng lưu trữ lớn là `super`, Android có thể phân bổ lại dung lượng trong giới hạn của từng nhóm. `super.img` có thể chứa dữ liệu của nhiều partition cùng bảng mô tả các khối thuộc về từng partition. · [Bài 07](../07-partition-image/README.md)

### SurfaceFlinger

Dịch vụ đồ họa này nhận các lớp hình ảnh từ ứng dụng và giao diện hệ thống, phối hợp với phần cứng hiển thị để ghép thành khung hình người dùng nhìn thấy trên màn hình. · [Bài 00](../00-nhap-mon/README.md)

### symbol

Tên đại diện cho hàm hoặc biến mà công cụ liên kết hay bộ nạp cần tìm. Ví dụ, khi nạp module nhân, lỗi `Unknown symbol` có thể chỉ ra hàm cần dùng chưa được nhân hoặc module khác cung cấp. · [Bài 06](../06-treble-gki/README.md)

### sysctl

Lệnh này cho phép xem và trong một số trường hợp điều chỉnh tham số của nhân đang chạy. Nếu gõ trên máy phát triển thì kết quả thuộc máy đó. VM Android có nhân và cấu hình riêng. · [Lab 1](../lab-01-cuttlefish/README.md)

### system

Partition `system` chứa phần nền tảng dùng chung như chương trình hệ thống, thư viện và khung phần mềm Android. Ví dụ, đường dẫn `/system/bin` chứa nhiều lệnh thực thi trên thiết bị. · [Bài 07](../07-partition-image/README.md)

### System API

API được Android công bố cho nhóm phần mềm hệ thống xác định, thường có chú thích `@SystemApi`. Ứng dụng biên dịch với SDK công khai có thể không thấy phương thức này. · [Lab 4](../lab-04-rro/README.md)

### system call

Cách chương trình trong không gian người dùng yêu cầu nhân thực hiện thao tác được quản lý, chẳng hạn đọc dữ liệu từ tệp bằng `read()`. Nhân kiểm tra yêu cầu trước khi thực hiện. · [Bài 02](../02-linux-kernel/README.md)

### system service

Thành phần nền tảng quản lý một chức năng chung cho nhiều ứng dụng. Ví dụ, dịch vụ quản lý gói theo dõi ứng dụng đã cài. Nhiều dịch vụ Java chạy trong [system_server](#system_server), một số dịch vụ khác chạy riêng. · [Bài 04](../04-art-system-services/README.md)

### system_ext

Partition `system_ext` chứa phần mở rộng gắn chặt với phiên bản nền tảng Android và có thể cần cập nhật cùng `system`. Trên thiết bị, thường truy cập nội dung tại `/system_ext`. · [Bài 07](../07-partition-image/README.md)

### system_server

Process do Zygote tạo trong lúc Android khởi động. Nhiều dịch vụ Java cùng chạy trong process này nên có chung PID. Dùng `adb shell pidof system_server` để tìm PID. Xem lớp [SystemServer](#systemserver). · [Bài 04](../04-art-system-services/README.md)

### SystemServer

Mã trong [SystemServer.java](../../frameworks/base/services/java/com/android/server/SystemServer.java) tổ chức khởi động các nhóm dịch vụ. Khi đọc mã, tìm tên lớp `SystemServer`. Khi xem danh sách process, tìm [system_server](#system_server). · [Bài 04](../04-art-system-services/README.md)

## T

### tag

Tên gắn với một mốc trong lịch sử kho mã. Ví dụ, `android-16.0.0_r2` chỉ đợt phát hành dùng cho giáo trình. Trong nhật ký Android, tag lại là nhãn nguồn của bản ghi. · [Bài 11](../11-source-tree/README.md)

### target

Tùy câu lệnh, đích có thể là cả cấu hình sản phẩm Android hoặc một đầu ra cần tạo. Trong `m CarSettings`, đích yêu cầu là module CarSettings. · [Bài 00](../00-nhap-mon/README.md)

### TARGET_ARCH

Biến này cho biết kiến trúc chính mà hệ thống đang biên dịch phần mềm cho thiết bị. Ví dụ, `x86_64` trong cấu hình xe ảo. Máy dùng để biên dịch có thể dùng kiến trúc khác. · [Bài 14](../14-product-lunch/README.md)

### TARGET_DEVICE

Tên thiết bị đã được hệ thống dựng xác định từ cấu hình sản phẩm. Trong bài thực hành, giá trị này cũng xuất hiện ở cuối đường dẫn `out/target/product/vsoc_x86_64_only`. · [Bài 14](../14-product-lunch/README.md)

### TARGET_PRODUCT

Tên sản phẩm được chọn trong phiên dựng. Sau `lunch`, dùng `get_build_var TARGET_PRODUCT` để kiểm tra mình đang dựng đúng sản phẩm nào. · [Bài 14](../14-product-lunch/README.md)

### targetName

Thuộc tính trong khai báo RRO cho biết nhóm `overlayable` nào sẽ nhận giá trị thay thế. Trong bài MyBrand, `android:targetName="Dashboard"` phải khớp tên nhóm do ứng dụng đích khai báo. · [Lab 4](../lab-04-rro/README.md)

### targetPackage

Thuộc tính trong khai báo RRO nhận diện ứng dụng sẽ được thay đổi tài nguyên. Trong [tệp mẫu](../lab-02-mybrand/mau/Theme/AndroidManifest.xml), giá trị là `com.mybrand.platforminfo`. · [Lab 4](../lab-04-rro/README.md)

### technical review

Hoạt động đánh giá thiết kế hoặc thay đổi mã dựa trên yêu cầu, bằng chứng chạy thử và rủi ro. Ví dụ, người rà soát có thể kiểm tra giao diện có tương thích với bên gọi cũ hay không. · [Bài 20](../20-testing-review/README.md)

### thread

Đơn vị công việc mà bộ lập lịch có thể cấp CPU. Nhiều luồng trong cùng process dùng chung không gian địa chỉ nhưng có ngăn xếp riêng. Ứng dụng thường tách luồng giao diện và luồng xử lý nền. · [Bài 02](../02-linux-kernel/README.md)

### TID

**Thread Identifier**

Số Linux dùng để phân biệt các luồng. Các luồng cùng một process có chung PID ở cấp ứng dụng nhưng mỗi luồng có TID riêng. Luồng đứng đầu nhóm có TID bằng PID. · [Bài 03](../03-process-thread-memory/README.md)

### timeout

Khoảng thời gian tối đa bên gọi chấp nhận chờ kết quả. Khi hết hạn, bên gọi có thể báo lỗi dù công việc bên nhận vẫn đang tiếp tục. · [Bài 09](../09-hal-stable-aidl/README.md)

### timestamp

Giá trị ghi nhận thời điểm xảy ra sự kiện. Khi so sánh nhật ký của máy phát triển và VM, cần kiểm tra hai bên dùng cùng mốc thời gian và đơn vị đo. · [Bài 05](../05-boot/README.md)

### trace

Một trace ghi lại các sự kiện theo trục thời gian, chẳng hạn lúc một luồng chạy, đợi CPU hoặc gọi Binder. Dùng để xác định bước nào làm một thao tác mất nhiều thời gian. · [Bài 17](../17-debug/README.md)

### transaction

Một lần gửi mã thao tác và dữ liệu tới một đối tượng Binder. Với lời gọi đồng bộ, bên gọi chờ phản hồi. Với [oneway](#oneway) qua process khác, bên gọi không chờ xử lý xong. · [Bài 08](../08-binder-aidl/README.md)

### Treble

Project Treble xác định ranh giới giao tiếp giữa phần hệ thống và phần do nhà cung cấp triển khai. Nhờ đó có thể nâng cấp nền tảng khi phần thiết bị hiện có vẫn đáp ứng yêu cầu tương thích. · [Bài 06](../06-treble-gki/README.md)

### trigger

Trong tệp `.rc`, một sự kiện như `boot` hoặc điều kiện như `property:sys.boot_completed=1` có thể khiến init đưa nhóm lệnh liên quan vào hàng đợi thực thi. · [Bài 05](../05-boot/README.md)

### trunk_staging

Một số dòng gợi ý `lunch` có tên này. Trên cây mã đang học, bài 14 dùng [bp2a](#bp2a) vì cấu hình `trunk_staging` không có sẵn để chọn. · [Bài 14](../14-product-lunch/README.md)

### type

Thành phần trong nhãn dùng để xét quyền. Ví dụ, trong `u:object_r:system_file:s0`, `system_file` là kiểu của đối tượng. Kiểu áp dụng cho process còn được gọi là [domain](#domain). · [Bài 16](../16-selinux/README.md)

## U

### UART

**Universal Asynchronous Receiver/Transmitter**

Mạch truyền và nhận từng ký tự qua các đường tín hiệu nối tiếp. Khi tích hợp bo mạch, kỹ sư có thể đọc nhật ký khởi động qua UART ngay cả khi Android chưa chạy được ADB. · [Bài 15](../15-bring-up/README.md)

### UI

**User Interface**

Phần mà người dùng nhìn thấy và tương tác, chẳng hạn nút bấm và danh sách. Luồng giao diện xử lý nhiều thao tác đầu vào và cập nhật hiển thị nên cần tránh để luồng này chờ lâu. · [Bài 03](../03-process-thread-memory/README.md)

### UID

**User Identifier**

Android thường cấp UID riêng cho từng ứng dụng trong phạm vi một người dùng Android để tách quyền truy cập. Hai process của cùng ứng dụng có thể chung UID nhưng có [PID](#pid) khác nhau. · [Bài 08](../08-binder-aidl/README.md)

### uname

Ví dụ, `uname -m` in kiến trúc máy mà nhân báo cáo. So sánh với `adb shell uname -m` để biết máy phát triển và máy Android có cùng kiến trúc hay không. · [Bài 01](../01-phan-cung-bsp/README.md)

### unit test

Kiểm tra riêng một đơn vị mã như hàm hoặc lớp với dữ liệu đầu vào đã biết. Ví dụ, kiểm tra hàm định dạng tên hãng xe bằng chuỗi mẫu trước khi nối tới dịch vụ xe. · [Bài 20](../20-testing-review/README.md)

### uptimeMillis

Phương thức `SystemClock.uptimeMillis()` đo thời gian từ lúc khởi động, loại trừ khoảng thiết bị ngủ sâu. Lấy hiệu hai lần đọc để đo một khoảng hoạt động. · [Lab 3](../lab-03-platform-info/README.md)

### user

Trong `am get-current-user`, user là người dùng đang hoạt động trên thiết bị. Trong tên cấu hình dựng, `user` là biến thể dành cho sử dụng thực tế, hạn chế khả năng gỡ lỗi. · [Bài 00](../00-nhap-mon/README.md)

### userdata

Vùng lưu trữ có thể ghi, thường được gắn tại `/data`. Android dùng nơi này để lưu ứng dụng cài thêm, dữ liệu riêng của ứng dụng và nhiều thiết lập hệ thống. · [Bài 07](../07-partition-image/README.md)

### userdata.img

File này cung cấp dữ liệu ban đầu cho [userdata](#userdata) hoặc lưu nội dung của nó, tùy cách VM quản lý ổ đĩa. Bạn có thể thấy ứng dụng đã cài và thiết lập cũ sau khi đổi bản hệ thống vì VM vẫn giữ trạng thái dữ liệu người dùng từ lần chạy trước. · [Lab 1](../lab-01-cuttlefish/README.md)

### userdebug

Biến thể này dựa trên cấu hình `user` nhưng bổ sung khả năng phục vụ phát triển và chẩn đoán. Phù hợp khi cần kiểm tra hành vi gần bản phát hành với nhiều công cụ hơn. · [Bài 14](../14-product-lunch/README.md)

### userspace

Môi trường chạy ứng dụng, thư viện và process dịch vụ bên ngoài nhân Linux. Khi cần truy cập phần cứng hoặc tài nguyên được bảo vệ, chương trình yêu cầu nhân qua [system call](#system-call). · [Bài 02](../02-linux-kernel/README.md)

### USS

**Unique Set Size**

Chỉ tính các trang RAM dành riêng cho process. Với 6 MiB riêng và 8 MiB dùng chung với một process khác, USS là 6 MiB. Cùng ví dụ đó có [PSS](#pss) 10 MiB và [RSS](#rss) 14 MiB. · [Bài 03](../03-process-thread-memory/README.md)

## V

### variant

Một phiên bản tạo ra từ cùng nguồn với lựa chọn cấu hình khác. Ví dụ, cùng thư viện có thể có biến thể cho máy phát triển và thiết bị. Ở cấp sản phẩm, `eng`, `userdebug` và `user` là các biến thể Android. · [Bài 12](../12-soong-kati-ninja/README.md)

### vbmeta

**Verified Boot Metadata**

Cấu trúc dữ liệu của [AVB](#avb) chứa thông tin như giá trị băm, gốc cây băm hoặc tham chiếu tới phần xác minh khác. Thiết bị dùng thông tin đã xác thực này để kiểm tra nội dung partition. Tệp thường gặp là `vbmeta.img`. · [Bài 18](../18-avb-ota-apex/README.md)

### VehicleHal

Trong mã Java của CarService, `VehicleHal` điều phối yêu cầu và sự kiện giữa các dịch vụ phụ trách từng nhóm thuộc tính và lớp kết nối VHAL. [IVehicle](#ivehicle) là tên giao diện AIDL ở ranh giới với dịch vụ phần cứng. · [Bài 19](../19-aaos-vhal/README.md)

### vendor

Trong tên `vendor.img`, vendor chỉ partition chứa phần mềm chuyên biệt cho thiết bị như dịch vụ HAL, thư viện và cấu hình của nhà cung cấp. Ví dụ, dù mã mẫu nằm trong `vendor/mybrand`, [product_specific](#product_specific) vẫn có thể chỉ định cài ứng dụng vào `product`. · [Bài 06](../06-treble-gki/README.md)

### vendor_available

Trong Soong, `vendor_available: true` cho phép module phù hợp có biến thể để mã phía vendor sử dụng. Việc đưa thư viện vào một bản Android cụ thể còn phụ thuộc cấu hình và quan hệ giữa các module. · [Bài 13](../13-bp-mk/README.md)

### vendor_boot

Khi phần khởi động riêng cho thiết bị được đặt ở partition `vendor_boot`, `vendor_boot.img` chứa dữ liệu khởi động riêng cho thiết bị, chẳng hạn ramdisk của nhà cung cấp và cây mô tả phần cứng. Bộ nạp dùng chúng cùng các thành phần khởi động chung. · [Bài 07](../07-partition-image/README.md)

### VHAL

**Vehicle Hardware Abstraction Layer**

Giao diện này cho Android đọc, ghi hoặc nhận thay đổi của dữ liệu xe qua các thuộc tính có mã và kiểu xác định. Ví dụ, Android hỏi `INFO_MAKE` qua [IVehicle](#ivehicle). Phần thực thi có thể lấy dữ liệu từ xe thật hoặc bộ mô phỏng. · [Giao diện VHAL](https://source.android.com/docs/automotive/vhal) · [Bài 19](../19-aaos-vhal/README.md)

### Video

Chuỗi khung hình hiển thị theo thời gian. Ví dụ, video 30 fps có 30 khung hình mỗi giây. Khi phát video đã nén, bộ giải mã tạo lại các khung hình để hiển thị. Nếu có tiếng nhưng mất hình, có thể kiểm tra riêng [codec](#codec) video và nơi nhận khung hình từ [MediaCodec](#mediacodec).

### VINTF

**Vendor Interface**

Cơ chế mô tả những gì mỗi phía cung cấp và yêu cầu. Android đối chiếu [manifest](#manifest) với [compatibility matrix](#compatibility-matrix) để đánh giá hai phía có thể hoạt động cùng nhau hay không. · [Bản khai VINTF](https://source.android.com/docs/core/architecture/vintf/objects) · [Bài 10](../10-vintf/README.md)

### VintfStability

Trong AIDL, chú thích `@VintfStability` đánh dấu giao diện hoặc kiểu dữ liệu cần giữ tương thích qua ranh giới giữa hệ thống và nhà cung cấp. Module còn cần quản lý phiên bản phù hợp. · [Bài 09](../09-hal-stable-aidl/README.md)

### virtio

Trình điều khiển trong máy khách và phần mềm trên máy chủ dùng chung quy ước trao đổi dữ liệu. Ví dụ, Android có thể dùng ổ đĩa ảo qua `virtio-blk` mà không cần biết máy chủ lưu dữ liệu trên ổ nào. · [Bài 01](../01-phan-cung-bsp/README.md)

### Virtual A/B

Với các dynamic partition, Android có thể kết hợp dữ liệu hiện tại với những khối thay đổi để tạo phiên bản mới, giảm nhu cầu lưu hai bản đầy đủ. Sau khi khởi động thành công, hệ thống [merge](#merge) thay đổi vào dữ liệu nền. · [Bài 18](../18-avb-ota-apex/README.md)

### visibility

Thuộc tính Soong quy định những gói mã nguồn nào được khai báo phụ thuộc vào module. Lỗi visibility khi dựng liên quan đến quan hệ mã nguồn. Quyền tra cứu ứng dụng đã cài thuộc [package visibility](#package-visibility). · [Bài 13](../13-bp-mk/README.md)

### VM

**Virtual Machine**

Môi trường mô phỏng một máy tính có bộ xử lý, bộ nhớ và thiết bị riêng theo góc nhìn của hệ điều hành khách. Cuttlefish dùng VM để chạy Android trên máy phát triển. · [Lab 1](../lab-01-cuttlefish/README.md)

### VMM

**Virtual Machine Monitor**

Phần mềm tạo, điều khiển VM và cung cấp thiết bị ảo cho hệ điều hành khách. Ví dụ, `crosvm` có thể sử dụng KVM để chạy CPU ảo trên máy Linux. · [Lab 1](../lab-01-cuttlefish/README.md)

### VNDK

**Vendor Native Development Kit**

Cơ chế trước đây cung cấp một tập thư viện C/C++ cho thành phần vendor hoặc product. Android bắt đầu ngừng sử dụng cơ chế VNDK từ Android 15. Khi đọc mã cũ, cần đối chiếu [tài liệu VNDK](https://source.android.com/docs/core/architecture/vndk) với phiên bản thiết bị đang hỗ trợ. · [Bài 06](../06-treble-gki/README.md)

### vsoc_x86_64_only

Trong cấu hình Cuttlefish của giáo trình, tên này chọn thiết bị chỉ dùng môi trường 64 bit và xuất hiện trong thư mục kết quả `out/target/product/vsoc_x86_64_only`. · [Bài 01](../01-phan-cung-bsp/README.md)

### VTS

**Vendor Test Suite**

Bộ kiểm thử này kiểm tra các thành phần cấp thấp như nhân Linux và giao diện HAL. Ví dụ, bài kiểm thử VHAL có thể gọi giao diện phần cứng xe và đối chiếu kết quả với yêu cầu của giao diện. · [Bài 20](../20-testing-review/README.md)

## W

### Wi-Fi

Công nghệ mạng cục bộ không dây, thường viết là WiFi trong tài liệu dự án. Trên Android, ứng dụng có thể dùng `WifiManager` để tra thông tin kết nối. Thiết bị có thể đã kết nối với điểm truy cập Wi-Fi mà vẫn chưa có đường ra Internet. · [Mã nguồn Wi-Fi](../../packages/modules/Wifi/)

### worker

Đơn vị nhận công việc để thực hiện ngoài luồng đang phục vụ giao diện. Ví dụ, một luồng nền chờ kết quả Binder rồi chuyển dữ liệu về luồng giao diện để cập nhật màn hình. · [Bài 03](../03-process-thread-memory/README.md)

### WSL

**Windows Subsystem for Linux**

Môi trường cho phép chạy công cụ Linux trên Windows. Chạy được lệnh Linux chưa đủ để khởi động Cuttlefish. Máy còn cần đáp ứng yêu cầu ảo hóa của cấu hình đang dùng. · [Lab 1](../lab-01-cuttlefish/README.md)

## X

### x86_64

Tên thường gặp trong `uname -m` và `TARGET_ARCH`. Hai thiết bị cùng kiến trúc có thể thực thi cùng loại mã máy nhưng vẫn cần cấu hình khởi động và driver phù hợp với từng thiết bị. · [Bài 01](../01-phan-cung-bsp/README.md)

### XML

**Extensible Markup Language**

Định dạng văn bản dùng thẻ, thuộc tính và quan hệ lồng nhau để mô tả dữ liệu. Ví dụ, thẻ `<activity>` của `AndroidManifest.xml` khai báo một thành phần giao diện. · [Bài 10](../10-vintf/README.md)

### xTS

Cách gọi chung các bộ kiểm thử (Test Suite) trong dự án Android, cũng thường viết là XTS. Chữ `x` đại diện cho phần tên thay đổi. Khi đọc báo cáo “xTS failed”, hãy xem tên bộ kiểm thử và module bị lỗi.

- [CTS](#cts) kiểm tra hành vi của nền tảng Android mà ứng dụng quan sát được.
- [VTS](#vts) kiểm tra các thành phần như nhân Linux và [HAL](#hal).
- [GTS](#gts) kiểm tra yêu cầu liên quan đến dịch vụ Google trong chương trình đối tác.

Xem thêm [Certification](#certification) và [Bài 20](../20-testing-review/README.md).

## Z

### Zygote

Zygote chuẩn bị môi trường ART và nạp trước các lớp dùng chung. Khi cần tạo process ứng dụng, hệ thống có thể yêu cầu Zygote [fork](#fork) rồi thiết lập danh tính và môi trường riêng cho ứng dụng. · [Bài 00](../00-nhap-mon/README.md)

### ZygoteInit

Trong [ZygoteInit.java](../../frameworks/base/core/java/com/android/internal/os/ZygoteInit.java), phương thức `main()` tổ chức nạp trước các thành phần chung, có thể tạo `system_server` và bắt đầu xử lý yêu cầu tạo process. · [Bài 05](../05-boot/README.md)
