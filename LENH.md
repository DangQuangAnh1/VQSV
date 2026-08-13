# Danh sách lệnh

```bash
./run-game.sh
```
Mở game.

```bash
~/.jdks/jdk-26.0.2+10/bin/java -cp "exe/VQSV Liet Hoa Rebuild/tools" AddCurrency [moneyDelta] [badgeDelta]
```
Cộng tiền + huy hiệu vào save (mặc định +1.000.000 tiền, +10.000 huy hiệu).

```bash
~/.jdks/jdk-26.0.2+10/bin/java -cp "exe/VQSV Liet Hoa Rebuild/tools" AddItems [soLuong]
```
Cộng số lượng cho 18 item túi đồ (bóng bắt, thuốc hồi phục, item nhiệm vụ...) — mặc định +100 mỗi item.

```bash
~/.jdks/jdk-26.0.2+10/bin/java -cp "exe/VQSV Liet Hoa Rebuild/tools" DumpSave
```
Xem đúng nội dung save hiện tại (chỉ đọc, không sửa gì).

```bash
./rebuild.sh <file.java> [file2.java ...]
```
Build lại sau khi sửa code `.java`.

```bash
"exe/VQSV Liet Hoa Rebuild/app/jar-extracted/install-modded.sh"
```
Cài bản đã build vào game để chạy thật.

```bash
"exe/VQSV Liet Hoa Rebuild/app/jar-extracted/restore-original.sh"
```
Khôi phục lại bản gốc, bỏ hết mod.

```bash
cd "exe/VQSV Liet Hoa Rebuild/app/jar-extracted" && ~/.jdks/jdk-26.0.2+10/bin/jar --update --file="../vqsv-liet-hoa-rebuild.modded.jar" <duong-dan-file-trong-jar>
```
Sửa data (giftcode, item, skill...) mà không cần build code.
