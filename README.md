# Học Android Platform trên AOSP 16 r2

[Thẩm định và đính chính](KIEM-DINH.md) · [Giáo trình PDF](AOSP_Giao_trinh_Chinh_quy_v2.pdf) · [Bản Word](AOSP_Giao_trinh_Chinh_quy_v2.docx) · [Lộ trình 8 tuần và đồ án](LO-TRINH.md)

**Mới bắt đầu?** [Mở bài 00](00-nhap-mon/README.md) · [Tra từ điển A–Z](tu-dien/README.md) · [Tra lệnh và ký hiệu](tu-dien/lenh.md)
**Chuyên đề** · [Từ bộ nhớ trống đến lần khởi động Android đầu tiên](tu-bo-nho-trong-den-android/README.md)


[Android Platform](tu-dien/README.md#android-platform) là nền tảng gồm [OS](tu-dien/README.md#os) (Operating System), thư viện và dịch vụ cho ứng dụng. [AOSP](tu-dien/README.md#aosp) (Android Open Source Project) là dự án mã nguồn mở Android. [AAOS](tu-dien/README.md#aaos) (Android Automotive OS) là Android chạy trên máy tính của xe.

Trong mỗi bài, cụm từ có liên kết ở lần xuất hiện đầu đưa bạn đến mục giải nghĩa. Ví dụ, [CarSettings](tu-dien/README.md#carsettings) là tên [module](tu-dien/README.md#module) dùng khi tạo phần mềm, còn `com.android.car.settings` là [package](tu-dien/README.md#package) mà Android nhận diện. Bạn có thể thực hành đọc mã nguồn của cả 20 chương trước khi khởi động được VM.

Cuối lộ trình, bạn sẽ tạo [product](tu-dien/README.md#product) kế thừa VM [Cuttlefish](tu-dien/README.md#cuttlefish), làm [Dashboard](tu-dien/README.md#dashboard), truyền dữ liệu giữa hai process qua [Binder](tu-dien/README.md#binder) và đổi tiêu đề bằng [RRO](tu-dien/README.md#rro) (Runtime Resource Overlay).

> **Sửa trước khi chạy** — Hàm [lunch](tu-dien/README.md#lunch) chọn cấu hình để [build](tu-dien/README.md#build). Cây r2 này thiếu cấu hình [trunk_staging](tu-dien/README.md#trunk_staging) của Lab 1–2. Dùng `aosp_cf_x86_64_auto-bp2a-eng` theo ghi chú hiện có. `bp2a-userdebug` cũng chọn được. [Bài 14](14-product-lunch/README.md) giải thích từng phần của tên này. Xem [kết quả thử](KIEM-DINH.md) trước khi build. Không cần đồng bộ lại mã bằng `repo sync`.

<a id="chay-lenh"></a>
## Cách chạy lệnh

Dùng shell [Bash](tu-dien/README.md#bash) tại **gốc AOSP**, không đứng trong docs. Các đường dẫn liên kết mở trong checkout. Lệnh `rg` dùng ripgrep. Chạy từng khối theo thứ tự, đọc kết quả trước khi tiếp tục. Khi gặp lỗi lunch hay build, dừng trước bước kế tiếp.

```bash
cd /home/kpit/aosp-build/android-16.0.0_r2
test -f build/envsetup.sh && git -C device/google/cuttlefish describe --tags --exact-match
bash docs/lab-02-mybrand/kiem-tra.sh
```

- **Thực hành trên mã nguồn** cần Bash, rg, Git và các công cụ có sẵn trong cây AOSP. Kiểm tra mẫu dùng trình biên dịch Java `javac` của [JDK](tu-dien/README.md#jdk) (Java Development Kit) 21 trong cây. Các lệnh đọc kết quả biên dịch giả định thư mục mặc định `out` đã tồn tại. Nếu thiếu tệp trong `out`, có thể quá trình biên dịch chưa đến bước tạo tệp đó.
- **Sau lunch** dùng hàm m, get_build_var và biến ANDROID_PRODUCT_OUT trong cùng phiên Bash. [Lab 1](lab-01-cuttlefish/README.md) hướng dẫn baseline. Không tự chạy full build nếu chưa kiểm tra RAM và dung lượng.
- **Khi có VM** dùng [ADB](tu-dien/README.md#adb) (Android Debug Bridge), công cụ kết nối Android. Chạy `adb devices -l`, xác nhận đúng VM Cuttlefish. Nếu có nhiều thiết bị, đặt `export ANDROID_SERIAL='serial-cua-VM'` bằng serial thật. Dùng `adb shell am get-current-user` vì user hiển thị trong AAOS có thể khác 0.
- **Khi có MyBrand** cần hoàn thành Lab 2 và 3. Bộ [mã mẫu](lab-02-mybrand/mau/) chưa thay đổi product thực. Chỉ [bước tạo có --apply](lab-02-mybrand/README.md) mới chép mẫu ra ngoài docs.

## Học bằng hình ảnh

[Mở bộ 50 hình minh họa và sơ đồ luồng · PDF 25 trang](hinh/so-do-aosp-16.pdf)

Mỗi bài có hai hình trong thư mục `hinh/`. Mở bản xem trước Markdown và bấm vào hình để phóng to. Hình đầu giải thích các thành phần. Hình sau cho thấy thứ tự xử lý hoặc các nhánh cần kiểm tra. Với sơ đồ có nhiều cột, đọc theo số thứ tự của mũi tên. Với sơ đồ Có/Không, đi xuống khi đạt và rẽ phải khi cần tìm nguyên nhân.

## Mục lục theo giáo trình

| Phần | Bài học | Trang giáo trình | Hình ảnh |
|---|---|---|---|
| I · Nền tảng | [00 · Nhập môn và bản đồ hệ điều hành](00-nhap-mon/README.md) | 3–4 | [Minh họa](00-nhap-mon/hinh/minh-hoa.svg) · [Luồng](00-nhap-mon/hinh/luong.svg) |
| II · Hệ điều hành | [01 · Phần cứng, firmware và BSP](01-phan-cung-bsp/README.md) | 5 | [Minh họa](01-phan-cung-bsp/hinh/minh-hoa.svg) · [Luồng](01-phan-cung-bsp/hinh/luong.svg) |
|  | [02 · Linux kernel và system call](02-linux-kernel/README.md) | 6 | [Minh họa](02-linux-kernel/hinh/minh-hoa.svg) · [Luồng](02-linux-kernel/hinh/luong.svg) |
|  | [03 · Process, thread và bộ nhớ](03-process-thread-memory/README.md) | 7 | [Minh họa](03-process-thread-memory/hinh/minh-hoa.svg) · [Luồng](03-process-thread-memory/hinh/luong.svg) |
|  | [04 · ART, Zygote và system service](04-art-system-services/README.md) | 8 | [Minh họa](04-art-system-services/hinh/minh-hoa.svg) · [Luồng](04-art-system-services/hinh/luong.svg) |
|  | [05 · Từ reset đến Launcher](05-boot/README.md) | 9 | [Minh họa](05-boot/hinh/minh-hoa.svg) · [Luồng](05-boot/hinh/luong.svg) |
|  | [06 · Treble, GKI và ranh giới tương thích](06-treble-gki/README.md) | 10 | [Minh họa](06-treble-gki/hinh/minh-hoa.svg) · [Luồng](06-treble-gki/hinh/luong.svg) |
|  | [07 · Partition, image và mount point](07-partition-image/README.md) | 11 | [Minh họa](07-partition-image/hinh/minh-hoa.svg) · [Luồng](07-partition-image/hinh/luong.svg) |
| III · Giao tiếp | [08 · Binder IPC và AIDL](08-binder-aidl/README.md) | 12 | [Minh họa](08-binder-aidl/hinh/minh-hoa.svg) · [Luồng](08-binder-aidl/hinh/luong.svg) |
|  | [09 · HAL và Stable AIDL](09-hal-stable-aidl/README.md) | 13 | [Minh họa](09-hal-stable-aidl/hinh/minh-hoa.svg) · [Luồng](09-hal-stable-aidl/hinh/luong.svg) |
|  | [10 · VINTF, manifest và compatibility matrix](10-vintf/README.md) | 14 | [Minh họa](10-vintf/hinh/minh-hoa.svg) · [Luồng](10-vintf/hinh/luong.svg) |
| IV · Build | [11 · Đọc source tree và tìm đúng project](11-source-tree/README.md) | 15 | [Minh họa](11-source-tree/hinh/minh-hoa.svg) · [Luồng](11-source-tree/hinh/luong.svg) |
|  | [12 · Soong, Kati và Ninja](12-soong-kati-ninja/README.md) | 16 | [Minh họa](12-soong-kati-ninja/hinh/minh-hoa.svg) · [Luồng](12-soong-kati-ninja/hinh/luong.svg) |
|  | [13 · Chọn Android.bp hay Make](13-bp-mk/README.md) | 17 | [Minh họa](13-bp-mk/hinh/minh-hoa.svg) · [Luồng](13-bp-mk/hinh/luong.svg) |
|  | [14 · Product, device, board và lunch](14-product-lunch/README.md) | 18 | [Minh họa](14-product-lunch/hinh/minh-hoa.svg) · [Luồng](14-product-lunch/hinh/luong.svg) |
| V · Thực hành | [Lab 1 · Baseline Cuttlefish AAOS](lab-01-cuttlefish/README.md) | 19 | [Minh họa](lab-01-cuttlefish/hinh/minh-hoa.svg) · [Luồng](lab-01-cuttlefish/hinh/luong.svg) |
|  | [Lab 2 · Tạo product MyBrand kế thừa Cuttlefish](lab-02-mybrand/README.md) | 20 | [Minh họa](lab-02-mybrand/hinh/minh-hoa.svg) · [Luồng](lab-02-mybrand/hinh/luong.svg) |
|  | [Lab 3 · Đóng gói Dashboard vào product.img](lab-03-platform-info/README.md) | 21 | [Minh họa](lab-03-platform-info/hinh/minh-hoa.svg) · [Luồng](lab-03-platform-info/hinh/luong.svg) |
|  | [Lab 4 · RRO, quyền đặc biệt và System API](lab-04-rro/README.md) | 22 | [Minh họa](lab-04-rro/hinh/minh-hoa.svg) · [Luồng](lab-04-rro/hinh/luong.svg) |
| VI · Bring-up | [15 · Bring-up thiết bị vật lý theo từng mốc](15-bring-up/README.md) | 23 | [Minh họa](15-bring-up/hinh/minh-hoa.svg) · [Luồng](15-bring-up/hinh/luong.svg) |
|  | [16 · Đọc SELinux denial và kiểm tra nhãn](16-selinux/README.md) | 24 | [Minh họa](16-selinux/hinh/minh-hoa.svg) · [Luồng](16-selinux/hinh/luong.svg) |
|  | [17 · Điều tra lỗi build, boot và runtime](17-debug/README.md) | 25 | [Minh họa](17-debug/hinh/minh-hoa.svg) · [Luồng](17-debug/hinh/luong.svg) |
| VII · Tích hợp | [18 · AVB, OTA, Virtual A/B và Mainline](18-avb-ota-apex/README.md) | 26 | [Minh họa](18-avb-ota-apex/hinh/minh-hoa.svg) · [Luồng](18-avb-ota-apex/hinh/luong.svg) |
|  | [19 · AAOS và một lần đọc INFO_MAKE](19-aaos-vhal/README.md) | 27 | [Minh họa](19-aaos-vhal/hinh/minh-hoa.svg) · [Luồng](19-aaos-vhal/hinh/luong.svg) |
|  | [20 · Kiểm thử, quản lý source và technical review](20-testing-review/README.md) | 28 | [Minh họa](20-testing-review/hinh/minh-hoa.svg) · [Luồng](20-testing-review/hinh/luong.svg) |

**Phần VIII và phụ lục** · [Bài tổng kết, tuần 1–8](LO-TRINH.md) · [Đối chiếu nguồn](KIEM-DINH.md) · [Từ điển Anh–Việt, trang 31–35](AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=31)
