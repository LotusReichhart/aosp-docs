# Tám tuần học và đồ án MyBrand AAOS

[Mục lục](README.md) · [Bài tập gốc, trang 29](AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=29) · [Từ điển gốc](AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=31) · [Từ điển A–Z](tu-dien/README.md) · [Tra lệnh](tu-dien/lenh.md)

Mỗi tuần chọn một câu hỏi để điều tra. Đọc source trước, dự đoán đầu ra rồi mới đo. Nếu chưa có VM, hoàn thành cột mã nguồn và giữ riêng danh sách phép đo còn thiếu. Có thể chuẩn bị host theo [Lab 1](lab-01-cuttlefish/README.md) ngay từ tuần đầu.

| Tuần | Bài | Sản phẩm từ mã nguồn | Bằng chứng bổ sung khi có VM |
|---|---|---|---|
| 1 | [00](00-nhap-mon/README.md) đến [03](03-process-thread-memory/README.md) | Vẽ ranh giới user/kernel, tính RSS và PSS của hai process | Log PID/TID, meminfo trước và sau khi mở CarSettings |
| 2 | [04](04-art-system-services/README.md) đến [07](07-partition-image/README.md) | Trace PackageManager, vẽ chuỗi init đến SystemServer, lập bảng partition | Ba mốc boot và đường dẫn mount thực tế |
| 3 | [08](08-binder-aidl/README.md) | Đọc IProbe.java vừa sinh, chú thích Proxy, Stub và Parcel | Sau Lab 3 quay lại ghép PID client, server, caller |
| 4 | [11](11-source-tree/README.md) đến [14](14-product-lunch/README.md) | Ghi project, SHA, module, dependency và đường dẫn mong đợi | So APK host và kết quả pm path |
| 5 | [Lab 1](lab-01-cuttlefish/README.md) đến [Lab 3](lab-03-platform-info/README.md) | Chạy kiểm tra mẫu, so product gốc và MyBrand | So fingerprint, model, package và IPC |
| 6 | [09](09-hal-stable-aidl/README.md), [10](10-vintf/README.md), [15](15-bring-up/README.md) | Đối chiếu IVehicle, fragment và matrix, đánh dấu phần cần board | Kiểm tra init, APEX và instance trong service list |
| 7 | [Lab 4](lab-04-rro/README.md), [16](16-selinux/README.md) đến [18](18-avb-ota-apex/README.md) | Phân tích một denial, mô tả ảnh hưởng của đổi APK đến AVB | Tra cứu tiêu đề trước, sau và khi hoàn nguyên overlay |
| 8 | [19](19-aaos-vhal/README.md) và [20](20-testing-review/README.md) | Vẽ đường đi INFO_MAKE và chọn một test hồi quy | Demo Dashboard, chạy test và ghi giới hạn |

## Mẫu sổ thực hành

Sao chép phần dưới cho từng thí nghiệm. Giữ log cục bộ ở thư mục riêng. Tránh ghi log vào cây source hoặc công khai thông tin máy, xe và khách hàng.

```text
Ngày, người thực hiện, mục tiêu
Tag, project, SHA và thay đổi chưa commit
Product, release, variant, OUT_DIR
Thiết bị lab, user, fingerprint nếu có
Câu hỏi và dự đoán trước khi chạy
Tệp nguồn, symbol, lệnh theo thứ tự
Kết quả thực, đoạn log và timestamp
Giả thuyết đã loại trừ, lý do
Trạng thái đạt / lỗi / chưa đo
Cách hoàn nguyên và kiểm tra sau hoàn nguyên
```

## Đồ án cuối khóa

Từ một shell mới, trình bày cách tạo lại product và giải thích tại sao kế thừa board. Chứng minh APK đến từ product, thay tiêu đề qua overlay và hoàn nguyên. Dùng log minh họa hai process Binder. So sánh model của thiết bị Android với hãng xe giả lập. Nêu điều gì xảy ra nếu CarService ngắt kết nối hoặc property không được hỗ trợ.

Chỉ đánh dấu phần demo đã xong khi có bằng chứng runtime. Kiểm tra độc lập với API 36 chứng minh được bước biên dịch. Một thiết bị đủ điều kiện sản xuất còn cần quy trình ký, phục hồi, kiểm thử phần cứng, cập nhật và đánh giá tương thích riêng.

## Tự phỏng vấn

<details>
<summary>1. Vì sao build được APK mà không thấy trong ROM?</summary>

Module có thể chỉ được yêu cầu trực tiếp. Kiểm tra product chọn nó, đường cài đặt, bộ image mà máy thực sự dùng để boot và trạng thái ứng dụng theo user.
</details>

<details>
<summary>2. Treble khác GKI ở ranh giới nào?</summary>

Treble tổ chức giao diện giữa framework và phần triển khai vendor. GKI kiểm soát tương thích giữa phần kernel chung và module thông qua KMI.
</details>

<details>
<summary>3. VINTF khác Service Manager ở đâu?</summary>

VINTF giúp đối chiếu khai báo và yêu cầu tương thích. Service Manager cho biết dịch vụ Binder có thể được tìm thấy khi chạy. Còn cần gọi thử để xác nhận chức năng.
</details>

<details>
<summary>4. Boot animation lặp, kiểm tra gì trước?</summary>

Xác định mốc cuối có bằng chứng, khả năng dùng ADB, PID của system_server, trạng thái Zygote và crash log cùng thời điểm. Nếu chưa có ADB, tìm log host hoặc serial.
</details>

<details>
<summary>5. Tại sao chọn product cho Dashboard?</summary>

Đây là ứng dụng tùy biến thương hiệu dùng API công khai. Vendor dành cho phần triển khai gắn với thiết bị. Vị trí source không ấn định partition.
</details>

<details>
<summary>6. Tại sao kế thừa Cuttlefish?</summary>

Có thể đổi product và module trong khi giữ đường boot và cấu hình phần cứng đã kiểm tra. Sao chép toàn bộ dễ làm bản riêng lệch với upstream.
</details>

<details>
<summary>7. CTS pass đã đủ cho GMS chưa?</summary>

Chưa. Còn các yêu cầu tương thích và điều kiện riêng của chương trình đối tác. Không suy ra quyền cấp phép từ kết quả CTS.
</details>
