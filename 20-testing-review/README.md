# 20 · Kiểm thử, quản lý source và technical review

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 28](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=28) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=25)

Trong buổi [technical review](../tu-dien/README.md#technical-review), hãy chỉ ra mỗi phép thử kiểm tra được điều gì.

- [unit test](../tu-dien/README.md#unit-test) cô lập một phần logic. [integration test](../tu-dien/README.md#integration-test) xác nhận nhiều thành phần phối hợp. [atest](../tu-dien/README.md#atest) là công cụ chọn và chạy bài kiểm thử Android.
- [CTS](../tu-dien/README.md#cts) (Compatibility Test Suite) kiểm tra hành vi tương thích. CTS Verifier có những ca cần người thao tác. [VTS](../tu-dien/README.md#vts) (Vendor Test Suite) kiểm tra giao diện nhà cung cấp và các thành phần cấp thấp.
- [CDD](../tu-dien/README.md#cdd) (Compatibility Definition Document) là tài liệu yêu cầu tương thích. Kết quả pass chưa tự cấp quyền phân phối [GMS](../tu-dien/README.md#gms) (Google Mobile Services), bộ ứng dụng và dịch vụ của Google.

Trong hình, app là ứng dụng. [Binder](../tu-dien/README.md#binder) cho ứng dụng gọi dịch vụ ở process khác.

[![Phạm vi của từng loại kiểm thử](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Phạm vi của từng loại kiểm thử*

## Thực hành trên mã nguồn

Tệp [Android.bp](../tu-dien/README.md#androidbp) cho biết [module](../tu-dien/README.md#module) kiểm thử nào chứa class Java. [Git](../tu-dien/README.md#git) quản lý lịch sử từng kho mã. `log -1` in [commit](../tu-dien/README.md#commit) gần nhất, `status` xem trạng thái tệp. [Bash](../tu-dien/README.md#bash) là trình thực thi lệnh dùng cho tệp kiểm tra mẫu.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
t=packages/services/Car/tests/CarServiceTest
rg -n 'CarServicePropertyTest|CarPropertyManagerTest' "$t/Android.bp"
rg -n '@Test|void test' "$t/src/com/android/car/CarPropertyManagerTest.java" | head
git -C packages/services/Car log -1 --oneline
git -C device/google/cuttlefish status --short
bash docs/lab-02-mybrand/kiem-tra.sh
```

**Đọc kết quả.** Xác định module chứa class trước khi chạy. Chọn một test, viết lại theo ba bước chuẩn bị, tác động, xác nhận. Đọc [assertion](../tu-dien/README.md#assertion) để biết bài thử có thật sự gọi [VHAL](../tu-dien/README.md#vhal) (Vehicle Hardware Abstraction Layer) hay dùng đối tượng giả.

[manifest](../tu-dien/README.md#manifest) lưu dấu các kho mã. `pin` là cố định phiên bản. [baseline](../tu-dien/README.md#baseline) là trạng thái đã đo trước khi thay đổi để bạn so sánh kết quả. Cấu hình build gồm [product](../tu-dien/README.md#product), [release config](../tu-dien/README.md#release-config) và [variant](../tu-dien/README.md#variant).

Để tái hiện đúng bản [build](../tu-dien/README.md#build), ghi lại [revision](../tu-dien/README.md#revision) của từng kho bằng [SHA](../tu-dien/README.md#sha) (Secure Hash Algorithm) của commit, phần sửa cục bộ trong [diff](../tu-dien/README.md#diff) và [fingerprint](../tu-dien/README.md#fingerprint) của bản đang chạy.

[![Chuẩn bị bằng chứng cho buổi review](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Chuẩn bị bằng chứng cho buổi review*

Đọc từ hai nhánh đầu vào, ghép kết quả test với đúng revision rồi mới kết luận về bản build.

## Sau khi chọn bản build cho VM

[lunch](../tu-dien/README.md#lunch) là hàm chọn cấu hình build. Trong lệnh sau, trước dấu hai chấm là tên module, sau đó là tên đầy đủ của lớp kiểm thử.

```bash
atest CarServicePropertyTest:com.android.car.CarPropertyManagerTest
```

atest có thể build và cài test. Dùng thiết bị thực hành, giữ [log](../tu-dien/README.md#log) và nguyên nhân nếu không chạy được. Tách lỗi hạ tầng khỏi assertion thất bại. Bổ sung các ca riêng cho [MyBrand](../tu-dien/README.md#mybrand), sản phẩm giả định của bộ bài tập.

| Ca | Kết quả mong đợi |
|---|---|
| Baseline và product mới | Cùng [device](../tu-dien/README.md#device), khác fingerprint, ứng dụng mới nằm trên partition product |
| [IPC](../tu-dien/README.md#ipc) (Inter-Process Communication) | Hai [PID](../tu-dien/README.md#pid) (Process Identifier) khác nhau, [caller](../tu-dien/README.md#caller) khớp [client](../tu-dien/README.md#client) |
| Bật rồi tắt [RRO](../tu-dien/README.md#rro) (Runtime Resource Overlay) | Tiêu đề đổi và trở lại, model giữ nguyên |
| Không có cấu hình hoặc thiếu quyền | [Dashboard](../tu-dien/README.md#dashboard) vẫn mở, báo nguyên nhân thích hợp |
| Khởi động lại [VM](../tu-dien/README.md#vm) (Virtual Machine) | So lại fingerprint, người dùng và trạng thái ứng dụng |

**Hồ sơ review.** Dùng [Repo](../tu-dien/README.md#repo), công cụ quản lý nhiều kho Git, lưu manifest cố định SHA theo Lab 1. Lưu riêng diff, tệp mới và cấu hình product nằm ngoài Repo. Ghi lý do chọn product, phạm vi [API](../tu-dien/README.md#api) (Application Programming Interface), lệnh tái tạo, kết quả, giới hạn và cách quay lại. Repo manifest không lưu thay đổi chưa commit. Không đưa [blob](../tu-dien/README.md#blob) độc quyền, khóa hay dữ liệu xe vào bản chia sẻ. [Bài tổng kết](../LO-TRINH.md) có mẫu báo cáo.

---

**Mở mã nguồn** · [Android.bp](../../packages/services/Car/tests/CarServiceTest/Android.bp) · [CarPropertyManagerTest.java](../../packages/services/Car/tests/CarServiceTest/src/com/android/car/CarPropertyManagerTest.java)

[← AAOS và một lần đọc INFO_MAKE](../19-aaos-vhal/README.md) · [Mục lục](../README.md) · [Tổng kết →](../LO-TRINH.md)
