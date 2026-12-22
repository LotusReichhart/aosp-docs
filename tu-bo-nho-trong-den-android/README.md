# Từ bộ nhớ trống đến lần khởi động Android đầu tiên

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md)

**Một bo mạch chưa có hệ điều hành thì lấy gì để chạy trình cài đặt?** Trên nhiều bo mạch, CPU có thể chạy đoạn mã đầu tiên nằm sẵn trong chip. Máy tính bên ngoài phối hợp với bo mạch để ghi phần mềm vào bộ nhớ lưu trữ. Android chỉ bắt đầu chạy sau khi thiết bị đã có đủ thành phần để khởi động.

## 1. “Trống” đến mức nào?

| Trạng thái thiết bị | Thành phần có thể tiếp nhận dữ liệu |
|---|---|
| Bộ nhớ eMMC hoặc UFS chưa được lập trình | Nếu SoC hỗ trợ chế độ nạp qua USB, Boot ROM có thể nhận một chương trình nạp nhỏ và cho chạy trong RAM. Nhà máy cũng có thể lập trình bộ nhớ bằng thiết bị chuyên dụng. |
| Đã có bootloader nhưng chưa có Android | Bootloader có thể nhận lệnh Fastboot nếu có hỗ trợ và cho phép ghi. |
| Đã có Android | Hệ thống có thể cài bản cập nhật OTA theo cơ chế của thiết bị. |

**Boot ROM** là mã khởi động có sẵn trong chip. Khi nghe “flash ROM Android”, từ *ROM* lại là cách gọi thông dụng của một bản phần mềm. Nạp Android thường giữ nguyên Boot ROM.

Đây là lý do kết nối USB với bo mạch mới chưa chắc đã chạy được Fastboot. Phía bo mạch phải có phần mềm hiểu giao thức đó.

### 1.1. Vì sao PC mới lắp đọc được USB cài Windows? Android có làm vậy được không?

Trên PC mới lắp, **ổ SSD có thể trống nhưng bo mạch chủ đã có firmware UEFI** trong chip nhớ riêng. CPU thực thi mã đó khi bật nguồn. UEFI có thể khởi tạo phần cứng, nhận bàn phím và USB, rồi hiển thị trình đơn chọn thiết bị khởi động. Hệ điều hành sau này nằm trên ổ lưu trữ của máy.

Khi bạn chọn USB cài Windows, có hai giao diện nối tiếp nhau, mỗi giao diện do một phần mềm khác nhau cung cấp.

1. **Trình đơn chọn USB** thuộc UEFI. Bạn thường dùng tệp ISO trên một máy khác để tạo USB khởi động được. UEFI tìm và chạy chương trình khởi động EFI trên USB. Chỉ chép tệp `.iso` vào USB thông thường thì chưa đủ.
2. **Màn hình chọn ổ đĩa và bấm cài Windows** thuộc Windows Setup. Lúc này máy đã khởi động một môi trường Windows nhỏ gọi là Windows PE từ bộ cài. SSD vẫn có thể hoàn toàn trống vì môi trường đó chạy từ RAM.

**Android cũng có thể có màn hình cài đặt nếu nhà sản xuất chuẩn bị sẵn môi trường đó.** Khác biệt dễ thấy nhất là thiết bị nào điều khiển cổng USB và chương trình nào đang chạy trước khi cài.

| Tình huống | Ai đọc dữ liệu cài đặt? | Bạn thao tác ở đâu? |
|---|---|---|
| PC khởi động từ USB | PC đọc bộ cài trên USB | Trình đơn UEFI rồi Windows Setup trên PC |
| Bo mạch có Fastboot qua USB | Máy tính đọc các image và gửi qua cáp. Bo mạch nhận dữ liệu để ghi | Thường trên máy tính kết nối với bo mạch |
| Thiết bị có môi trường khôi phục (recovery) | Recovery có thể đọc gói cập nhật từ bộ nhớ ngoài nếu được hỗ trợ | Trình đơn recovery hoặc máy tính kết nối |

Nếu bộ nhớ bo mạch trống đến mức chưa có cả bootloader lẫn recovery, hãy quay lại dòng đầu của bảng ở mục 1. Muốn có một nút “Cài đặt”, trước hết phải có chương trình chạy được để vẽ nút đó và xử lý thao tác của bạn.

## 2. Thứ gì thực sự được ghi vào thiết bị?

Trên máy build, **image** là tệp mô tả dữ liệu cần ghi. Trên thiết bị, **phân vùng** là vùng lưu trữ có tên và phạm vi xác định. Công cụ nạp xử lý định dạng image rồi ghi dữ liệu vào vị trí tương ứng. Với image dạng sparse, công cụ có thể bỏ qua các vùng trống.

Ví dụ minh họa cho một thiết bị dùng phân vùng động, lược bỏ các khe A/B và một số thành phần phụ.

| Dữ liệu đầu vào | Đích trên thiết bị | Vai trò |
|---|---|---|
| Thông tin bố trí bộ nhớ, chẳng hạn GPT | Vùng chứa bảng phân vùng | Xác định vị trí các phân vùng vật lý |
| Bootloader của bo mạch | Vùng khởi động do nền tảng quy định | Khởi tạo phần cứng và nạp các thành phần tiếp theo |
| `boot.img` | `boot` | Chứa nhân Linux |
| `init_boot.img` nếu có | `init_boot` | Chứa ramdisk chung cho giai đoạn khởi động sớm |
| `vbmeta.img` | `vbmeta` | Chứa thông tin phục vụ xác minh khi khởi động |
| `super.img` đầy đủ | `super` | Chứa thông tin bố trí và dữ liệu của các phân vùng logic như `system`, `product`, `vendor` |

Đây là bảng mô tả, không phải thứ tự flash. Nếu `super.img` đã chứa dữ liệu của `product`, việc thấy cả `product.img` trong thư mục build không có nghĩa phải ghi cả hai. Phân vùng dữ liệu người dùng cũng có thể được định dạng trên thiết bị.

### 2.1. Nhân Linux có sẵn từ lúc nào? PC có nhân không?

**Nhân hệ điều hành (kernel)** là phần quản lý CPU, bộ nhớ, tiến trình và quyền truy cập thiết bị thông qua trình điều khiển. PC chạy Windows cũng cần nhân. Windows dùng nhân Windows NT, còn Android và các bản phân phối như Ubuntu dùng nhân Linux. Cùng một PC có thể chạy Windows hôm nay và Ubuntu ngày mai mà vẫn dùng CPU đó.

Android dùng Linux vì nền tảng Android được xây dựng dựa trên các cơ chế mà Linux cung cấp, từ lập lịch tiến trình, bộ nhớ ảo, tài khoản người dùng đến trình điều khiển phần cứng. Ví dụ, khi Android tạo tiến trình cho ứng dụng, nhân Linux cấp mã tiến trình và quản lý vùng nhớ của nó. Bạn không cần cài Ubuntu trước khi cài Android.

Để biết nhân Linux “có sẵn” hay chưa, hãy xét từng thời điểm.

| Thời điểm | Nhân Linux của Android ở đâu? |
|---|---|
| Bo mạch có bộ nhớ hoàn toàn trống | Chưa có trên bộ nhớ đó. Boot ROM vẫn có thể chạy. |
| Đã chuẩn bị bộ image trên máy tính | Với cấu hình minh họa ở trên, nhân đã nằm trong `boot.img`, có thể được biên dịch sẵn trước khi đóng gói. |
| Đã flash và tắt nguồn | Nhân nằm trong phân vùng `boot`. Dữ liệu vẫn còn dù CPU chưa chạy nhân. |
| Bật nguồn | Bootloader nạp nhân vào RAM rồi chuyển quyền thực thi cho nhân. Sau đó nhân mới chạy `init`. |

Một thiết bị có thể vào recovery ngay cả khi Android chính bị lỗi. Recovery cũng cần một nhân để chạy và có thể dùng chung nhân với Android chính, tùy cách thiết bị đóng gói các image. Tương tự, Windows PE chạy được trước khi bạn cài Windows vì bộ cài đã mang theo nhân của nó.

## 3. Một APK đi từ máy build tới màn hình như thế nào?

Giả sử ứng dụng PlatformInfo được chọn vào sản phẩm và cài ở phân vùng `product`.

```text
Máy build
  Android.bp + mã nguồn + tài nguyên
    → Soong sinh quy tắc, Ninja chạy các công cụ
    → product/app/PlatformInfo/PlatformInfo.apk
    → product.img
    → super.img nếu đóng gói chung

Thiết bị sau khi nạp và khởi động
  bộ nhớ UFS/eMMC
    → phân vùng vật lý super
    → phân vùng logic product
    → hệ thống tệp được gắn tại /product
    → /product/app/PlatformInfo/PlatformInfo.apk
```

Android đọc được APK vì hệ thống tệp đã lưu cả nội dung tệp lẫn cấu trúc thư mục. Vì vậy, khi mở `/product`, bạn thấy thư mục `app/` thay vì một tệp `product.img` chờ giải nén.

## 4. Khi rút cáp và bật nguồn, ai chạy trước?

1. CPU chạy Boot ROM. Mã này tìm và nạp giai đoạn khởi động tiếp theo.
2. Chuỗi bootloader khởi tạo phần cứng, thực hiện các bước xác minh theo cấu hình rồi chuyển quyền điều khiển cho nhân Linux.
3. Nhân Linux khởi tạo trình điều khiển và chạy tiến trình `init` đầu tiên.
4. Trong quá trình khởi động, `init` thiết lập các phân vùng cần thiết, gắn hệ thống tệp và khởi chạy các dịch vụ, trong đó có Zygote.
5. Zygote tạo tiến trình `system_server`. Dịch vụ quản lý gói quét các APK và đọc thông tin khai báo. Launcher có thể hiển thị ứng dụng có mục khởi chạy phù hợp.

Bộ nhớ lưu trữ giữ dữ liệu khi mất điện. Khi chạy, hệ thống đưa các phần mã và dữ liệu cần dùng vào RAM. Thiết bị không cần nạp lại firmware từ máy tính mỗi lần bật nguồn.

### 4.1. Zygote làm gì khi bạn chạm vào biểu tượng ứng dụng?

`PlatformInfo.apk` là một tệp trên bộ nhớ. Để mã trong đó chạy, Android cần một **tiến trình** có vùng nhớ và mã định danh riêng (PID). **Zygote là tiến trình Android chuẩn bị sẵn để tạo các tiến trình con** cho ứng dụng và cho một số thành phần hệ thống.

Khi máy khởi động, `init` khởi chạy Zygote. Trong tiến trình này, môi trường chạy mã Android (ART) đã được khởi tạo. Zygote thường nạp trước nhiều lớp và tài nguyên dùng chung, tạo `system_server` rồi chờ yêu cầu tạo tiến trình. Các dịch vụ quản lý ứng dụng chạy trong `system_server`.

Giả sử bạn vừa bật máy và chạm vào biểu tượng PlatformInfo lần đầu, khi ứng dụng chưa có tiến trình.

1. Launcher gửi yêu cầu mở màn hình của PlatformInfo đến dịch vụ hệ thống.
2. Dịch vụ trong `system_server` xác định cần tạo tiến trình và gửi yêu cầu cho Zygote.
3. Trong luồng thông thường, Zygote gọi `fork()`. Nhân Linux tạo tiến trình con có PID mới. Android thiết lập danh tính người dùng (UID), quyền và môi trường riêng cho tiến trình đó.
4. Tiến trình con nạp mã của PlatformInfo và chạy màn hình được yêu cầu. Zygote tiếp tục chờ để phục vụ ứng dụng khác.

Sơ đồ dưới đây biểu diễn quan hệ cha con giữa các tiến trình trong ví dụ này.

```text
init
└── zygote64
    ├── system_server      ← yêu cầu tạo tiến trình ứng dụng
    ├── tiến trình Launcher
    └── tiến trình PlatformInfo
```

**Vì sao cách này giúp mở ứng dụng nhanh hơn?** Tiến trình con kế thừa trạng thái ART đã chuẩn bị sẵn. Với cơ chế *copy-on-write*, cha và con ban đầu có thể cùng dùng một trang nhớ vật lý. Khi một tiến trình ghi vào trang nhớ riêng được chia sẻ theo cách này, nhân tạo bản sao cho bên ghi. Nhờ đó, mỗi ứng dụng giảm được công việc khởi tạo và vẫn có vùng nhớ riêng.

Nếu bạn bấm Home rồi mở lại PlatformInfo khi tiến trình vẫn còn, Android có thể dùng lại tiến trình đó. Đóng màn hình và kết thúc tiến trình là hai sự kiện khác nhau.

**Đối chiếu với mã nguồn AOSP** trong [init.zygote64.rc](../../system/core/rootdir/init.zygote64.rc), dòng đầu khai báo lệnh khởi chạy Zygote. Trong [ZygoteInit.java](../../frameworks/base/core/java/com/android/internal/os/ZygoteInit.java), tìm `preload(`, `forkSystemServer(` và `runSelectLoop(` để lần theo các bước chuẩn bị, tạo tiến trình hệ thống và chờ yêu cầu.

## 5. Sau khi cài Android, ai bật máy, ai tắt máy và cái gì còn lại?

### 5.1. Khi Android chưa chạy, ai nhận ra bạn nhấn nút nguồn?

**Phần cứng có thể khởi động máy khi Android chưa chạy. Khi máy đang hoạt động, Android phối hợp với phần cứng để quản lý nguồn.** Cài hệ điều hành không làm thay đổi việc ai phải hành động trước khi CPU chạy được lệnh đầu tiên.

Hãy thử hình dung hai lần nhấn cùng một nút nguồn trên điện thoại còn pin.

- **Máy đã tắt hẳn.** Một mạch tiêu thụ rất ít điện, thường thuộc IC quản lý nguồn (PMIC), vẫn có thể theo dõi nút nguồn. Khi nhận tín hiệu bật máy hợp lệ, mạch cấp điện cho các thành phần theo trình tự và cho phép CPU bắt đầu chạy Boot ROM. Từ đây máy đi tiếp theo [trình tự khởi động ở mục 4](#4-khi-rút-cáp-và-bật-nguồn-ai-chạy-trước).
- **Máy đang mở.** Trình điều khiển trong nhân Linux có thể chuyển sự kiện nút nguồn lên Android. Tùy cấu hình, nhấn ngắn thường tắt màn hình, còn nhấn giữ có thể mở trình đơn nguồn hoặc gọi trợ lý. Một số thiết bị còn có cơ chế phần cứng để buộc khởi động lại khi phần mềm bị treo.

Trên xe chạy Android Automotive, tín hiệu đánh thức có thể đến từ vi điều khiển của xe (VMCU). Khi bạn tắt khóa điện, bộ điều khiển có thể cho Android ngủ, yêu cầu tắt máy hoặc cho hệ thống chạy thêm một lúc để hoàn tất công việc. Chỉ nhìn màn hình tối thì chưa biết xe đã chọn cách nào.

### 5.2. Khi chọn “Tắt nguồn”, Android dừng hay toàn bộ máy mất điện?

Khi bạn chọn **Tắt nguồn** và quá trình hoàn tất bình thường, Android ngừng chạy và phần cứng tắt nguồn các khối chính. Một số mạch vẫn có thể được cấp điện nếu thiết bị còn pin hoặc nguồn ngoài.

| Trạng thái | Android và CPU đang làm gì? | Điều gì xảy ra khi bật lại? |
|---|---|---|
| Chỉ tắt màn hình | Android vẫn có thể chạy, chẳng hạn để phát nhạc. Máy có thể chuyển sang ngủ sau đó. | Màn hình sáng lại mà không cần khởi động Android từ đầu. |
| Ngủ giữ RAM (suspend-to-RAM) | CPU chính tạm dừng thực thi, RAM vẫn được cấp điện để giữ trạng thái. | Hệ thống tiếp tục từ trạng thái đã giữ trong RAM. |
| Tắt máy (shutdown) | Android đã dừng, CPU chính ngừng chạy. Mạch nhận nút nguồn, đồng hồ hoặc mạch sạc có thể còn điện. | Máy khởi động lại từ đầu và tạo các tiến trình mới. |
| Mất mọi nguồn điện, kể cả nguồn dự phòng | Không còn mạch nào được cấp điện. RAM thông thường mất nội dung. | Phải cấp điện trở lại. Dữ liệu đã ghi bền vững trên bộ nhớ flash vẫn còn. |

**Vì sao phải chờ máy tắt xong?** Khi bạn chọn tắt máy, Android vẫn cần chạy thêm một lúc để các dịch vụ kết thúc công việc. Hệ thống ghi dữ liệu còn chờ xuống bộ nhớ lưu trữ, tháo các hệ thống tệp khi có thể, rồi yêu cầu nhân Linux thực hiện bước tắt nguồn qua cơ chế của bo mạch. Nếu điện mất đột ngột giữa lúc ghi, thay đổi mới nhất có thể bị mất hoặc dữ liệu đang ghi có thể bị hỏng.

Có thể lần theo yêu cầu này trong AOSP từ [ShutdownThread.java](../../frameworks/base/services/core/java/com/android/server/power/ShutdownThread.java) với lời gọi `PowerManagerService.lowLevelShutdown(reason)` đến phần xử lý `ANDROID_RB_POWEROFF` trong [reboot.cpp của init](../../system/core/init/reboot.cpp).

### 5.3. Vì sao cài một lần mà mất điện nhiều lần vẫn còn Android?

**Cài đặt là ghi dữ liệu vào bộ nhớ lưu trữ. Khởi động là đọc lại dữ liệu đó để chạy.** Hai loại bộ nhớ tham gia vào hai việc này giữ thông tin theo những cách khác nhau.

| Loại bộ nhớ | Cách giữ thông tin | Ví dụ trong Android |
|---|---|---|
| RAM chính (thường là DRAM) | Điện tích trong các ô nhớ rò dần nên mạch phải làm tươi định kỳ khi có điện. | Trạng thái đang chạy của Zygote, ứng dụng và nội dung bạn đang gõ |
| NAND flash trong eMMC hoặc UFS | Một lớp cách điện giúp giữ điện tích trong ô nhớ ngay cả khi ngắt nguồn. | Nhân Linux trong `boot`, các APK và tệp bạn đã lưu |

Khi ghi vào NAND flash, mạch điều khiển dùng điện áp để thay đổi lượng điện tích được giữ trong ô nhớ. Lượng điện tích này làm thay đổi ngưỡng điện áp tại đó transistor dẫn điện. Lần sau khi có nguồn, mạch đọc đo ngưỡng đó để suy ra các bit đã ghi. **Cần điện để đọc và ghi, nhưng không cần cấp điện liên tục để giữ các bit.** Khả năng lưu giữ vẫn có giới hạn theo thời gian, nhiệt độ và độ hao mòn của chip.

Lấy ví dụ bạn chụp một bức ảnh, đợi ảnh lưu xong rồi tắt máy.

- **Trước khi tắt**, mã ứng dụng máy ảnh và tệp ảnh đã lưu nằm trên bộ nhớ flash. Tiến trình máy ảnh cùng các khung hình xem trước đang dùng RAM.
- **Sau khi bật lại**, Android tạo Zygote mới. Khi bạn mở thư viện ảnh, ứng dụng đọc lại tệp ảnh từ bộ nhớ flash. Tiến trình máy ảnh của lần chạy trước đã kết thúc.

Cũng như bức ảnh, các thành phần Android đã ghi vào bộ nhớ flash vẫn ở đó qua nhiều lần bật máy. Ngay cả khi chọn **Khôi phục cài đặt gốc**, thiết bị Android thông thường xóa dữ liệu người dùng và giữ các phân vùng hệ điều hành. Vì vậy máy có thể hiện lại màn hình thiết lập ban đầu mà không cần tải và cài lại Android.

## 6. Kiểm tra trên bản build Cuttlefish của bạn

Chạy tại gốc AOSP. Các lệnh sau chỉ đọc dữ liệu trên máy build.

```bash
(
  cd out/target/product/vsoc_x86_64_only || exit 1
  grep '^ro.product.product.name=' product/etc/build.prop
  ls -lh boot.img product.img super.img
  find product/app -name '*.apk' | head
)
```

Dòng đầu cho biết sản phẩm đã build. Với `aosp_cf_x86_64_auto`, đây là Android Automotive dành cho máy ảo Cuttlefish x86_64. Lệnh cuối liệt kê APK trong thư mục chuẩn bị đóng gói trên máy build.

**Có thể lấy thư mục này để nạp cho một bo mạch ô tô mới không?** Không. Bộ image ở đây dành cho phần cứng ảo. Với bo mạch thật, cần đối chiếu tài liệu của nhà sản xuất để chọn đúng chương trình nạp ban đầu, bootloader, firmware phần cứng, sơ đồ phân vùng và bản Android tương thích. Thư mục đầu ra AOSP có thể chỉ cung cấp một phần của gói firmware hoàn chỉnh.

Đọc tiếp [Bài 05 về khởi động](../05-boot/README.md), [Bài 07 về phân vùng và image](../07-partition-image/README.md) và [Bài 15 về đưa Android lên bo mạch](../15-bring-up/README.md).
