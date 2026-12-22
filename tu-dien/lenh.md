# Đọc lệnh thực hành trên Linux và Android

[Từ điển A–Z](README.md) · [Về mục lục](../README.md)

Đọc từ trái sang phải. Nếu lệnh bắt đầu bằng `adb shell`, phần sau chạy trên thiết bị đã chọn. Nếu gõ trực tiếp `uname -m` trong terminal của máy build, kết quả thuộc máy build. So sánh với `adb shell uname -m` để xem kiến trúc máy Android.

## Tìm mã trên máy Linux

```bash
rg -n 'name: "CarSettings"|overrides:' packages/apps/Car/Settings/Android.bp
```

- `rg` là ripgrep, công cụ tìm kiếm văn bản. `-n` in số dòng. `-g Android.bp` giới hạn theo tên tệp.
- Dấu nháy đơn giữ nguyên mẫu tìm kiếm. Dấu gạch đứng bên trong mẫu nghĩa là “hoặc”. Trong ví dụ này, tìm dòng chứa tên module CarSettings hoặc thuộc tính overrides.
- Phần cuối là đường dẫn tương đối từ nơi bạn đứng. Khi chạy các bài, hãy đứng ở gốc cây AOSP có tệp `build/envsetup.sh`.

| Ký hiệu hoặc lệnh | Cách hiểu |
|---|---|
| `pwd`, `cd`, `ls` | In thư mục hiện tại, chuyển thư mục, liệt kê nội dung. |
| `.`, `..`, `~` | Thư mục hiện tại, thư mục cha, thư mục cá nhân. |
| `*`, `{a,b}` | Khớp nhiều tên tệp hoặc tạo hai phiên bản của một chuỗi trong Bash. |
| `cf=device/google/cuttlefish` và `"$cf"` | Đặt biến rồi đọc giá trị. Nháy kép giữ đường dẫn thành một đối số. |
| `$(...)` trong Bash | Chạy lệnh rồi lấy đầu ra, ví dụ `$(adb shell am get-current-user)`. Trong Make và genrule, cú pháp tương tự do công cụ build xử lý. |
| `grep`, `head`, `tail`, `cut`, `tr` | Lọc dòng, lấy phần đầu hoặc cuối, cắt trường hay ký tự, thay hoặc xóa ký tự. |
| `cat`, `find`, `file`, `diff` | In tệp, tìm theo đường dẫn, nhận diện định dạng, so sánh tệp. |
| Dấu gạch đứng ngoài nháy | Chuyển đầu ra lệnh bên trái thành đầu vào lệnh bên phải. Trong `adb shell ps -A \| grep vehicle`, grep chạy trên host. |
| `&&`, `>`, `2>&1`, `tee` | Chỉ chạy tiếp khi thành công, ghi đè đầu ra vào tệp, gộp lỗi vào đầu ra, vừa lưu vừa in. |
| `mktemp`, `mktemp -d` | Tạo tệp tạm hoặc thư mục tạm với tên riêng. |
| `df -h`, `free -h`, `id -nG` | Xem dung lượng đĩa, RAM và nhóm của người chạy lệnh. `-h` chọn đơn vị dễ đọc trong hai lệnh đầu. |
| `git -C thư_mục` | Chạy Git trong kho mã ở thư mục chỉ định. `status` xem thay đổi, `log` xem lịch sử, `rev-parse HEAD` lấy mã phiên bản. |
| `repo manifest -r -o tệp.xml` | Ghi danh sách các kho Git và mã phiên bản đang dùng. Phải lưu riêng thay đổi chưa commit. |

## Chọn cấu hình và build

| Thành phần | Ý nghĩa trong bài |
|---|---|
| `source build/envsetup.sh` | Nạp các hàm hỗ trợ vào chính phiên Bash đang dùng. |
| `lunch aosp_cf_x86_64_auto-bp2a-eng` | Chọn sản phẩm Cuttlefish ô tô, cấu hình phát hành bp2a, biến thể phát triển eng. |
| `get_build_var TARGET_DEVICE` | Hỏi hệ build tên thiết bị đã chọn. Kỳ vọng `vsoc_x86_64_only` với ví dụ trên. |
| `--dumpvars-mode`, `--vars` | Yêu cầu công cụ điều phối build in các biến chỉ định. |
| `m -j2 MyBrandPlatformInfo` | Build riêng module ứng dụng với giới hạn số tác vụ song song. Cần tạo mẫu trước. Bỏ tên module có thể khởi động một lần build lớn. |
| `export OUT_DIR=...` | Đặt thư mục đầu ra cho các lệnh chạy sau. Dấu ba chấm là vị trí cần thay bằng đường dẫn thật. |
| `ANDROID_PRODUCT_OUT`, `ANDROID_HOST_OUT` | Hai thư mục kết quả dành cho thiết bị đích và cho công cụ trên máy build. |
| `launch_cvd --daemon` | Khởi chạy thiết bị ảo Cuttlefish ở nền. `stop_cvd` dừng máy tương ứng. |
| `atest` | Công cụ chạy kiểm thử Android. Trong tên bài thử, dấu hai chấm tách module và lớp kiểm thử. |

## Đọc lệnh ADB

```bash
adb devices -l
adb shell am get-current-user
adb shell pm path --user current com.android.car.settings
```

Đầu tiên xác nhận serial của VM. Khi có nhiều thiết bị, chọn bằng `adb -s SERIAL shell ...` hoặc đặt biến `ANDROID_SERIAL` theo hướng dẫn ở mục lục. Thay SERIAL bằng giá trị thật. Trên xe, người đang nhìn màn hình có thể khác người dùng hệ thống số 0.

| Lệnh | Bạn đang hỏi gì? |
|---|---|
| `adb shell getprop sys.boot_completed` | Android đã đặt cờ báo khởi động xong chưa? |
| `adb shell service list` và `service check` | Có những dịch vụ Binder nào? Có tìm được tên chỉ định hay không? |
| `adb shell ps -A -T` và `pidof` | Có process và luồng nào? PID của chương trình cụ thể là bao nhiêu? |
| `adb shell dumpsys meminfo` | Dịch vụ chẩn đoán báo dùng bao nhiêu bộ nhớ? |
| `adb shell am start` | Yêu cầu Android mở một màn hình. `-a` chọn hành động, `-n` chọn thành phần, `-W` đợi kết quả và `-S` dừng ứng dụng đích trước khi mở. |
| `adb shell cmd package resolve-activity` | Thành phần nào xử lý yêu cầu mở màn hình này? |
| `adb shell cmd overlay list`, `lookup` | Có gói ghi đè nào? Sau khi áp dụng, tài nguyên đang nhận giá trị nào? `enable` và `disable` thay đổi trạng thái. |
| `adb logcat -b crash -d` | In vùng nhật ký sự cố rồi thoát. `-b events` chọn sự kiện, `-s` lọc nhãn. |
| `adb shell getenforce`, `ps -AZ`, `ls -Z` | Xem chế độ thực thi SELinux, nhãn process và nhãn tệp. |

Những lệnh truy vấn và những lệnh làm thay đổi trạng thái nằm xen kẽ trong bài thực hành. Đọc tác dụng trước khi chạy, nhất là `--apply` trong Lab 2 và `enable`, `disable` trong Lab 4.
