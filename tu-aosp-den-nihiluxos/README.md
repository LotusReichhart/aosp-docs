# Từ AOSP đến NihiluxOS trên điện thoại Rosemary Raccoon

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Bài trước](../tu-bo-nho-trong-den-android/README.md)

Giả sử bạn phát triển NihiluxOS dựa trên Android 16. Bạn muốn chạy thử trên Cuttlefish trước khi đưa lên Rosemary Raccoon. Phần nào dùng lại được và phần nào phải viết cho chiếc điện thoại?

## 1. Đặt tên cho từng vai trò

| Tên trong ví dụ | Vai trò |
| --- | --- |
| AOSP | Mã nguồn Android nền tảng |
| NihiluxOS | Bản Android bạn tùy biến, có thể dùng cho nhiều máy |
| Nihilux | Tên hãng giả định, viết thường thành `nihilux` trong đường dẫn |
| Rosemary | Dòng sản phẩm (series) có thể gồm nhiều mẫu điện thoại |
| Rosemary Raccoon | Mẫu cụ thể trong dòng Rosemary, viết gọn là `rosemary-raccoon` |
| `rosemary_raccoon` | Mã thiết bị (`PRODUCT_DEVICE`) được chọn cho ví dụ này |
| `nihilux_rosemary_raccoon` | Tên sản phẩm mà hệ thống build dùng để chọn NihiluxOS cho máy này |
| Qualcomm hoặc MediaTek | Nhà cung cấp chip tích hợp (SoC), bao gồm CPU, GPU và nhiều khối chức năng khác |

Nếu bạn làm ROM cho máy do hãng khác sản xuất, có thể dùng tên hãng đó và mã máy có sẵn trong `device/<hãng>/<mã_máy>/`. Đổi tên ROM không bắt buộc đổi mã máy.

## 2. Một cách tổ chức mã nguồn

Các đường dẫn dưới đây tính từ thư mục gốc của cây AOSP. Đây là ví dụ thiết kế, chưa phải bộ cấu hình có thể build.

```text
<AOSP>/
├── frameworks/base/                 Framework Android và SystemUI
├── packages/apps/                   Các ứng dụng, ví dụ Settings
├── device/nihilux/rosemary-common/
│   └── device-common.mk             Cấu hình dùng chung trong dòng Rosemary
├── device/nihilux/rosemary_raccoon/
│   ├── AndroidProducts.mk
│   ├── nihilux_rosemary_raccoon.mk
│   ├── device.mk
│   ├── BoardConfig.mk
│   └── overlay/
└── vendor/
    └── nihilux/
        ├── config/common.mk         Lựa chọn chung cho NihiluxOS
        ├── apps/NihiluxHome/        Launcher riêng, có Android.bp
        └── rosemary_raccoon/                Thành phần riêng của máy nếu cần
```

### Khi Rosemary có thêm mẫu thứ hai

Giả sử Nihilux ra mắt thêm Rosemary Fox. Bạn tạo `device/nihilux/rosemary_fox/` cho mẫu mới. Vậy khi sửa một tính năng, bạn nên sửa ở đâu?

| Phạm vi thay đổi | Ví dụ | Tệp cần xem |
| --- | --- | --- |
| Mọi máy chạy NihiluxOS | Chọn launcher NihiluxHome | `vendor/nihilux/config/common.mk` |
| Raccoon và Fox | Chọn cùng một cấu hình âm thanh nếu hai máy dùng chung phần cứng âm thanh | `device/nihilux/rosemary-common/device-common.mk` |
| Chỉ Raccoon | Chọn cấu hình cảm biến camera riêng | `device/nihilux/rosemary_raccoon/device.mk` |

Tên dòng Rosemary do hãng đặt. Android không tự suy ra quan hệ giữa các mẫu từ tên thư mục. Để dùng chung cấu hình, cả Raccoon và Fox có thể thêm dòng sau vào `device.mk` của từng máy.

```make
$(call inherit-product, device/nihilux/rosemary-common/device-common.mk)
```

Nếu mới có Raccoon, bạn có thể bắt đầu với một thư mục `rosemary_raccoon/` rồi tách phần chung khi có mẫu thứ hai. Chỉ đưa vào `rosemary-common/` những cấu hình đã xác nhận phù hợp với cả hai máy.

### Có thể nhóm thiết bị theo dòng Rosemary và Sunflower không?

Có. Khi hãng có nhiều dòng máy, bạn có thể thay cách đặt thư mục ở trên bằng cấu trúc sau.

```text
device/nihilux/
├── rosemary/
│   ├── common/device-common.mk
│   ├── raccoon/
│   │   ├── AndroidProducts.mk
│   │   ├── nihilux_rosemary_raccoon.mk
│   │   ├── BoardConfig.mk
│   │   └── device.mk
│   └── fox/
└── sunflower/
    ├── common/device-common.mk
    └── otter/
```

Với cách này, giữ `PRODUCT_NAME := nihilux_rosemary_raccoon` và `PRODUCT_MODEL := Rosemary Raccoon`. So với ví dụ ở mục 3, cần đổi các giá trị sau.

| Thành phần | Giá trị khi nhóm theo dòng |
| --- | --- |
| `PRODUCT_DEVICE` | `raccoon` |
| Tệp được kế thừa trong `nihilux_rosemary_raccoon.mk` cho riêng máy | `device/nihilux/rosemary/raccoon/device.mk` |
| Tệp được kế thừa trong `device.mk` cho cả dòng | `device/nihilux/rosemary/common/device-common.mk` |
| Thư mục đầu ra mặc định | `out/target/product/raccoon/` |

Trong cây Android 16 này, [Soong](../../build/soong/ui/build/finder.go) tìm `AndroidProducts.mk` đệ quy. [product_config.mk](../../build/make/core/product_config.mk) lấy `TARGET_DEVICE` từ `PRODUCT_DEVICE`. Sau đó [board_config.mk](../../build/make/core/board_config.mk) tìm `*/$(TARGET_DEVICE)/BoardConfig.mk` với `-maxdepth 4` tính từ `device/` hoặc `vendor/`.

Đếm từ `device/` ta có `nihilux` (1), `rosemary` (2), `raccoon` (3), `BoardConfig.mk` (4). Thêm một cấp nữa sẽ vượt giới hạn tìm kiếm mặc định. Nếu Sunflower cũng có thư mục `raccoon/` chứa `BoardConfig.mk` riêng, hệ thống sẽ tìm thấy hai tệp và báo lỗi. Khi cần dùng lại tên mẫu, hãy chọn mã riêng như `sunflower_raccoon` cho cả tên thư mục cuối và `PRODUCT_DEVICE`.

### Mã nguồn dùng chung cho NihiluxOS

Bạn có thể đặt launcher và cấu hình chung trong `vendor/nihilux/`. Nếu muốn thay đổi cách SystemUI vẽ thanh trạng thái, hãy xem `frameworks/base/packages/SystemUI/`. Nếu chỉ thay giá trị tài nguyên được phép ghi đè, hãy cân nhắc dùng overlay. Không cần chép toàn bộ Android vào một thư mục mới.

## 3. Vì sao cần device/nihilux/rosemary_raccoon/?

Hãy hình dung hai máy cùng chạy NihiluxOS, dùng chung launcher nhưng khác màn hình, camera và cách chia phân vùng. Hệ thống build cần biết đang làm bản nào, chọn thành phần nào và đóng gói image ra sao.

| Tệp | Câu hỏi nó giúp trả lời |
| --- | --- |
| `AndroidProducts.mk` | Hệ thống build tìm tệp định nghĩa sản phẩm ở đâu? Biến `PRODUCT_MAKEFILES` đăng ký đường dẫn đó. |
| `nihilux_rosemary_raccoon.mk` | Sản phẩm tên gì, dùng cấu hình thiết bị nào, kế thừa những cấu hình chung nào? |
| `device.mk` | Máy cần những module, gói HAL, tệp cấu hình âm thanh hay quyền tính năng nào? Đây là tên tệp theo quy ước. |
| `BoardConfig.mk` | Kiến trúc đích là gì, dùng cấu hình kernel và cách đóng gói phân vùng nào? Có thể dùng chung một phần với bo mạch khác. |
| `overlay/` | Máy cần thay đổi tài nguyên nào, ví dụ hình dạng phần khuyết màn hình? Cần khai báo cách dùng overlay trong build. |

Ví dụ rút gọn trong `nihilux_rosemary_raccoon.mk` sau khi đã có cấu hình nền phù hợp với BSP của máy

```make
$(call inherit-product, device/nihilux/rosemary_raccoon/device.mk)
$(call inherit-product, vendor/nihilux/config/common.mk)

PRODUCT_NAME := nihilux_rosemary_raccoon
PRODUCT_DEVICE := rosemary_raccoon
PRODUCT_BRAND := Nihilux
PRODUCT_MODEL := Rosemary Raccoon
PRODUCT_MANUFACTURER := Nihilux
```

Trong `vendor/nihilux/config/common.mk` có thể có dòng sau

```make
PRODUCT_PACKAGES += NihiluxHome
```

Dòng này chọn module tên `NihiluxHome` đã được định nghĩa trong `Android.bp`. Chỉ tạo thư mục chưa làm app xuất hiện trong image. Để launcher trở thành màn hình chính mặc định còn cần cấu hình vai trò HOME phù hợp.

Khi chọn sản phẩm bằng `lunch`, bạn chọn cả cấu hình phát hành và biến thể build. Khi chạy `m`, hệ thống dùng cấu hình đã chọn để tạo các image. Với ví dụ này, đầu ra thường ở `out/target/product/rosemary_raccoon/`. Trong ví dụ này, `lunch` chọn sản phẩm `nihilux_rosemary_raccoon`, còn tên thư mục đầu ra lấy theo mã thiết bị `rosemary_raccoon`. Dấu gạch dưới là quy ước của ví dụ để dễ phân biệt với dấu gạch nối giữa các phần của lệnh `lunch`.

## 4. Qualcomm, MediaTek và Google cung cấp gì?

Nhà cung cấp SoC hoặc hãng máy thường cung cấp BSP (Board Support Package), tức bộ phần mềm hỗ trợ nền tảng phần cứng. Tùy thỏa thuận và thiết bị, bạn có thể nhận mã nguồn, module kernel, firmware, thư viện GPU, bản triển khai HAL và cấu hình mẫu. Một số thành phần chỉ có dạng tệp nhị phân dựng sẵn.

- Với Snapdragon, bạn có thể gặp `vendor/qcom/` hoặc `hardware/qcom/`.
- Với Dimensity, bạn có thể gặp `vendor/mediatek/` hoặc `hardware/mediatek/`.

Hãy theo cấu trúc của BSP thực tế. Hai máy cùng SoC vẫn có thể dùng cảm biến camera khác nhau. Khi ứng dụng mở camera, dịch vụ camera Android cần giao tiếp với HAL camera, rồi phần triển khai của hãng phối hợp với driver và phần cứng. Tạo thư mục mang tên hãng chip không cung cấp được các thành phần này.

Google Mobile Services (GMS), gồm Google Play services và Play Store, là bộ phần mềm riêng được cấp phép ngoài AOSP. Bạn có thể build NihiluxOS không có GMS. Nếu phân phối máy có GMS, cần làm theo điều kiện cấp phép và hướng dẫn tích hợp của Google. Tên thư mục `vendor/google/` tự nó không cho biết máy có GMS hay không.

## 5. Phân biệt vendor/ trong mã nguồn và /vendor trên máy

| Vị trí | Ý nghĩa |
| --- | --- |
| `<AOSP>/vendor/` | Nơi các bên có thể tổ chức mã nguồn, cấu hình và tệp dựng sẵn |
| `/vendor` trên điện thoại | Điểm gắn phân vùng chứa các thành phần đặc thù phần cứng |
| `/product` trên điện thoại | Nơi có thể cài các ứng dụng và tài nguyên tùy biến sản phẩm |

Ví dụ, app trong `vendor/nihilux/apps/` có thể được cài vào `/product` khi module Soong khai báo `product_specific: true`. Ngược lại, một HAL nằm trong `hardware/` có thể được cài vào `/vendor`. Quy tắc build quyết định đích cài đặt.

## 6. Nên thử trên Cuttlefish hay Rosemary Raccoon trước?

1. Tạo một sản phẩm thử nghiệm kế thừa cấu hình Cuttlefish phù hợp và dùng chung `vendor/nihilux/config/common.mk`. Thử launcher, giao diện và hành vi framework trên máy ảo.
2. Với Rosemary Raccoon, tìm BSP đúng phiên bản bo mạch, xác định kernel, chuỗi khởi động, sơ đồ phân vùng và các thành phần độc quyền cần thiết. Tích hợp chúng qua cấu hình thiết bị, khai báo giao diện HAL (VINTF) và chính sách SELinux.
3. Dùng lại cấu hình chung của NihiluxOS. Kiểm tra khởi động, hiển thị, cảm ứng, âm thanh, camera và kết nối trên máy thật.

Cuttlefish giúp kiểm tra phần trải nghiệm dùng chung. Máy ảo dùng phần cứng ảo riêng nên kết quả chạy trên đó chưa chứng minh Rosemary Raccoon có thể boot. Không dùng trực tiếp bộ image Cuttlefish để flash Rosemary Raccoon.

## Đọc thêm

- [Thực hành với MyBrand](../lab-02-mybrand/README.md)

- [AOSP hướng dẫn thêm thiết bị mới](https://source.android.com/docs/setup/create/new-device)
- [Các phân vùng Android và giao diện giữa system và vendor](https://source.android.com/docs/core/architecture/partitions)
- [Google Mobile Services](https://www.android.com/gms/)
