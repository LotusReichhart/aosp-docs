# Thẩm định giáo trình v2 trên android-16.0.0_r2

[Học từ đầu](README.md) · [Bản in PDF](AOSP_Giao_trinh_Chinh_quy_v2.pdf) · [Bản Word](AOSP_Giao_trinh_Chinh_quy_v2.docx) · [Từ điển A–Z](tu-dien/README.md) · [Tra lệnh](tu-dien/lenh.md)

**Kết luận ngày 18/12/2026** — Dùng được làm đề cương nhập môn Android Platform và AAOS. Các phân biệt process/thread, framework/HAL, Treble/GKI, manifest/matrix và module/image có cơ sở. Cần sửa lệnh chọn release, cách quan sát AAOS và hoàn thiện mã mẫu trước khi thực hành. Đây là tài liệu học tập tự biên soạn. Muốn kết luận thiết bị tương thích phải xét [CDD đúng phiên bản](https://source.android.com/docs/compatibility/cdd), kết quả kiểm thử và cấu hình thực tế.

## Hai bản có lệch nhau không?

Đã đọc 35 trang PDF, nội dung đoạn và ô bảng trong `word/document.xml`, đối chiếu 18 hình với danh sách hình PDF. Hai bản cùng 20 chương, 4 lab, lộ trình 8 tuần, 22 mục nguồn và 5 trang thuật ngữ. Khi bỏ đầu/chân trang PDF, chuẩn hóa Unicode NFKC và bỏ khoảng trắng, mỗi bản có 35.691 ký tự và cùng tần suất từng ký tự. Một số cột bảng đổi thứ tự khi trích PDF. Không phát hiện khác biệt kỹ thuật đáng kể. Phép so này không xác nhận từng pixel, thứ tự byte hoặc tính đúng của mọi phát biểu. Số trang ở các bài theo PDF.

## Những điểm ảnh hưởng đến bài thực hành

| Trang | Đánh giá và cách áp dụng cho r2 | Căn cứ |
|---|---|---|
| 3–6 | Sơ đồ là mô hình rút gọn. Có API chạy cục bộ, dịch vụ có thể đi qua nhiều process. Cây này có kernel prebuilt, không giả định có kernel source đầy đủ. | [BoardConfig](../device/google/cuttlefish/shared/BoardConfig.mk) |
| 7–8 | Ví dụ `com.android.settings` có thể đo nhầm app. CarSettings khai báo `overrides: ["Settings"]`. Giải quyết intent Settings cho user đang sử dụng trước khi đo. | [Module](../packages/apps/Car/Settings/Android.bp) và [manifest](../packages/apps/Car/Settings/AndroidManifest.xml) |
| 9–11 | Đọc boot chain như các mốc phụ thuộc. UI, user đã mở khóa và HAL sẵn sàng là những điều kiện riêng. GKI bảo đảm KMI trong phạm vi hỗ trợ. Mốc deprecate VNDK từ Android 15 là đúng. | [GKI](https://source.android.com/docs/core/architecture/kernel/generic-kernel-image), [VNDK](https://source.android.com/docs/core/architecture/vndk), [partition](https://source.android.com/docs/core/architecture/partitions) |
| 12 | Hình 9 phù hợp tìm system service theo tên. App dùng bindService nhận Binder qua ServiceConnection. PID chỉ dùng chẩn đoán, có thể bằng 0 với oneway. | [Binder.java](../frameworks/base/core/java/android/os/Binder.java) |
| 13–14 | IHealth là phác thảo. Với HAL AIDL qua system/vendor, kiểm tra cả version đã freeze, backend, fragment, binary, init và policy. VINTF mô tả tương thích, cần kiểm tra đăng ký và lời gọi riêng. | [AIDL HAL](https://source.android.com/docs/core/architecture/aidl/aidl-hals), [VINTF](https://source.android.com/docs/core/architecture/vintf/objects) |
| 15–17 | Phân biệt project Git và folder. Ví dụ genrule khai báo version.txt nhưng ghi hằng 1. Chương 13 có ví dụ đọc đầu vào. | [Soong](../build/soong/README.md) |
| 18–20, 30 | R15 trỏ r1. Trên r2, đường dẫn kế thừa đúng, release gợi ý lại thiếu. Thay `trunk_staging` bằng `bp2a`. Biến `PRODUCT_NAME` trong file cơ sở có thêm `only`, còn tên đăng ký với lunch là `aosp_cf_x86_64_auto`. | [Đăng ký](../device/google/cuttlefish/AndroidProducts.mk), [product](../device/google/cuttlefish/vsoc_x86_64_only/auto/aosp_cf.mk), [alias](../build/release/release_config_map.textproto), [build](https://source.android.com/docs/setup/build/building) |
| 19 | Lệnh `HOME=$PWD ./bin/launch_cvd` dành cho bundle đã giải nén. Khi chạy từ source, cần host tools và bộ image hoàn chỉnh từ cùng bản build. | [Cuttlefish](https://source.android.com/docs/devices/cuttlefish/get-started) |
| 20–21 | Bài 2 tham chiếu app của bài 3. Bộ mẫu đặt cả hai cùng lúc. Hai product dùng chung TARGET_DEVICE có thể ghi cùng thư mục đầu ra. Một lần build module hoặc productimage chưa chứng minh VM dùng image mới. | [Lab 2](lab-02-mybrand/README.md) |
| 22 | Overlay mẫu thiếu manifest và tài nguyên. User 0 có thể chạy nền trên AAOS. Kiểm chứng bằng user hiện hành, cả trước và sau khi bật. | [RRO](https://source.android.com/docs/core/runtime/rros), [multi-user](https://source.android.com/docs/automotive/users_accounts/multi_user) |
| 23–25 | Giữ cách nghiệm thu theo mốc. EACCES có nhiều nguyên nhân. Cần ghép AVC cùng thời điểm và nhãn. VM không xác nhận driver board thật. | [SELinux](https://source.android.com/docs/security/features/selinux) |
| 26 | Tách đường cài OTA khỏi đường xác minh lúc boot. Virtual A/B dùng snapshot và merge có điều kiện. Có APEX không cập nhật độc lập. | [Virtual A/B](https://source.android.com/docs/core/ota/virtual_ab), [Mainline](https://source.android.com/docs/core/ota/modular-system) |
| 27 | VHAL đã chuyển sang AIDL từ Android 13. Cấu hình CF này chọn vendor APEX, fragment V3 và backend gRPC. Tìm mỗi /vendor/etc/vintf/manifest có thể bỏ sót khai báo trong APEX. | [Tổng quan](https://source.android.com/docs/automotive/vhal), [mã CF](../device/google/cuttlefish/guest/hals/vehicle/VehicleService.cpp) |
| 28–35 | Lộ trình phù hợp nếu tách bài đọc mã và bài cần VM. CDD là tài liệu yêu cầu. Các tên trong từ điển giúp tra cứu, không đủ để suy ra quyền cấp phép hay chứng nhận đối tác. | [Kiểm thử Android](https://source.android.com/docs/core/tests) |

## Bằng chứng trên máy khi kiểm tra

`.repo/manifest.xml` nạp `default.xml`, revision mặc định là `refs/tags/android-16.0.0_r2`. Git của Cuttlefish trả về đúng tag. Đây là phép kiểm tra có phạm vi, chưa xác nhận mọi project sạch. Đã thực thi từng lệnh lunch ở shell con với OUT_DIR tạm riêng với bản build của bạn.

| Target | Kết quả |
|---|---|
| `aosp_cf_x86_64_auto-trunk_staging-userdebug` | Thất bại với `Missing config trunk_staging` |
| `aosp_cf_x86_64_auto-bp2a-eng` | Thành công, Android 16, BP2A.250605.031.A3, x86_64, vsoc_x86_64_only |
| `aosp_cf_x86_64_auto-bp2a-userdebug` | Thành công, cùng device và build ID |

Lần chạy có cảnh báo nsjail. BoardConfig có thể gọi dd để tạo `hibernation_swap.img` 4 GiB khi tên product chứa auto. Lượt đầu ghi cảnh báo thiếu thư mục trước khi tạo được file. Vì vậy lunch cũng có thể ghi dữ liệu.

Trong phiên kiểm tra, thấy khoảng 15 GiB RAM, 85 GiB trống, chưa thấy /dev/kvm, launch_cvd trong out/host hay bộ image của guest hoàn chỉnh. [Yêu cầu máy build AOSP hiện hành](https://source.android.com/docs/setup/start/requirements) nêu 64 GB RAM và 400 GB trống khi bắt đầu từ đầu. Đây là mốc hoạch định, không phải phép tính dung lượng còn cần cho build dở. `out/error.log` ghi các tác vụ bị hủy khi Ninja thoát. Chưa đủ bằng chứng quy cho thiếu RAM, Java hay CarSystemUI.

Giữ nguyên [ghi chú khởi động hiện có](start_config_command.txt). Không áp dụng dòng sysctl nới hạn chế AppArmor toàn máy. `newgrp` mở shell mới nên các hàm như lunch có thể biến mất. Hoàn tất cấu hình nhóm host theo hướng dẫn Cuttlefish, đăng nhập lại rồi mới source. Không thực hiện sync, full build, boot, flash hay thay đổi chính sách host trong lần thẩm định này.

## Xác minh bổ sung với bộ mẫu

Đã cho hệ build đọc hai tệp cấu hình mẫu qua thư mục tạm trong device/mybrand và dùng OUT_DIR tạm. `lunch mybrand_auto-bp2a-eng` thành công. Dumpvars trả về `vsoc_x86_64_only`, `MyBrand AAOS Lab`, `kernel/prebuilts/6.12/x86_64/kernel-6.12`, đích `product` và hai module MyBrand. Đã thu dọn cấu hình thử, chưa cài mã mẫu vào device hoặc vendor. [Kiểm tra độc lập](lab-02-mybrand/kiem-tra.sh) chạy thành công. Cần xác minh tiếp bằng Soong, full build và VM theo Lab 3–4.

## Cách tái kiểm tra và giới hạn của baseline

Đã chạy khối **Thực hành trên mã nguồn** ở 25 bài, kiểm tra cú pháp Bash của các khối lệnh và đích liên kết nội bộ. Script tạo mẫu đã được thử ở cây tạm với ba trường hợp là xem trước, tạo đủ 11 tệp và từ chối ghi đè khi tệp đã được sửa. Các bước adb, launch_cvd, m và atest vẫn là bài cần môi trường hoàn chỉnh.

Khi kiểm tra Git, HEAD Cuttlefish đúng tag nhưng working tree có thay đổi cục bộ. Ở Cuttlefish và system/sepolicy, diff đã xem chỉ liên quan dòng trống hoặc kết thúc dòng. Ở frameworks/base có thay đổi sẵn tại SystemServiceRegistry.java và services/core/Android.bp, trong đó có thêm phụ thuộc AIDL. Đã giữ nguyên. Baseline ở đây có nghĩa là product gốc của checkout hiện tại. Nếu so với bản phát hành sạch, cần tính cả các thay đổi cục bộ. Không gán nguyên nhân lỗi Ninja cho các thay đổi này khi chưa có log xác nhận.

```bash
git -C device/google/cuttlefish describe --tags --exact-match --dirty
git -C frameworks/base diff --stat
git -C system/sepolicy diff --stat
```
