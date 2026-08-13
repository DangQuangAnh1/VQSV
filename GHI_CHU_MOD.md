# Ghi chú source game — VQSV Liệt Hoa Rebuild

Phân tích source đã giải mã (`exe/VQSV Liet Hoa Rebuild/app/jar-extracted/java-src`,
488 file `.java` decompile bằng CFR) để xác định: **cái gì bị khoá bằng hash/mã hoá**
và **cái gì không bị khoá, mod thoải mái**.

## 1. Cơ chế khoá/mã hoá duy nhất trong game

Toàn bộ game chỉ có **hai** cơ chế kiểm tra/mã hoá, nằm ở hai class:

### 1a. `vqsv/integrity/ClientIntegrityGuard.java` — hash SHA-256, chạy lúc khởi động

Class này giữ một mảng `TRUSTED_ENTRIES` gồm đúng **5 mục**, mỗi mục là
(đường dẫn resource trong jar, SHA-256 kỳ vọng). Game gọi `verifyOrThrow()`
lúc start; sai bất kỳ hash nào → ném `IntegrityException`, game không chạy được.

| # | Resource bị khoá hash | Loại |
|---|---|---|
| 1 | `/vqsv/data/unified/pet-growth/unified-pet-growth-v4/profiles.csv` | data CSV |
| 2 | `/vqsv/data/unified/pet-growth/unified-pet-growth-v4/db.mid` | data nhị phân |
| 3 | `/vqsv/data/unified/rainbow-pets/unified-rainbow-pet-v3/pets.tsv` | data TSV |
| 4 | `/vqsv/game/VqsvSourceStoryState.class` | class Java |
| 5 | `/vqsv/integrity/OfficialStarterPetDefinition.class` | class Java |

Ngoài ra `requireOfficialStarter()` còn hard-code kiểm tra cấu hình pet khởi đầu
(slot 0, speciesId 68, level 7, quality 2, nature 2, skillA 40, skillB 45) —
đây chính là nội dung được "đảm bảo" bởi mục #5 ở trên.

**Chỉ 5 thứ này** là "bị khoá" theo đúng nghĩa: sửa nội dung mà không cập nhật lại
hash trong `ClientIntegrityGuard.java` (rồi compile lại **chính class đó**) sẽ làm
game báo lỗi "Sai chữ ký thành phần" và không mở được.
→ Vẫn mod được, nhưng phải tính lại SHA-256 và sửa `TRUSTED_ENTRIES` + build lại
`ClientIntegrityGuard.class` cùng lúc (đã ghi chú sẵn trong `rebuild.sh`).

### 1b. `vqsv/save/SaveEnvelopeCodec.java` — mã hoá AES/GCM cho **file save**

Dùng `AES/GCM/NoPadding` với key cố định để mã hoá/giải mã file save của người
chơi. Đây **không phải nội dung game** (text, ảnh, chỉ số quái...) mà là định dạng
lưu trữ tiến trình chơi — không liên quan tới việc mod nội dung.

**Không tìm thấy bất kỳ cơ chế mã hoá/nén/che giấu nào khác** trong toàn bộ
488 file java (đã grep `cipher|AES|xor|encrypt|obfuscat`) — mọi asset, script,
class khác đều ở dạng đọc được trực tiếp.

## 2. Những gì KHÔNG bị khoá — mod tự do

### 2a. Toàn bộ hệ dữ liệu "unified" (thiết kế game) — chỉ 3/~140 file bị khoá hash

Thư mục `vqsv/data/unified/` chứa rất nhiều bộ dữ liệu dạng CSV/TSV/JSON, có
nhiều **phiên bản** (v1, v2, v3...). Chỉ 2 file trong `pet-growth-v4` và 1 file
trong `rainbow-pets-v3` bị khoá (mục 1a). Mọi phiên bản khác và mọi category khác
đều tự do:

| Category | Ví dụ file có thể sửa |
|---|---|
| `items/unified-item-v1` | `items.tsv`, `aliases.tsv`, `removed.tsv`, `icon-manifest.tsv` |
| `skills/unified-skill-v5..v8` | `skills.tsv`, `learnsets.tsv`, `learnset-evolutions.tsv` |
| `evolutions/unified-evolution-v1` | `evolutions.tsv`, `ingredients.tsv`, `material-sources.tsv` |
| `badges/unified-badge-v1..v4` | `catalog.tsv` |
| `fashion/*` | `catalog.tsv`, `pool.tsv`, `tiers.tsv` |
| `battle-ai/unified-battle-ai-v2` | `decks.tsv`, `phases.tsv`, `policies.tsv`, `members.tsv` |
| `battle-formats/double-skill-scopes-v1` | `scopes.tsv` |
| `world-acquisition/unified-world-acquisition-v1` | `egg-pools.tsv`, `encounters.tsv`, `acquisition-routes.tsv` |
| `giftcodes/giftcodes-v3..v8` | `catalog.tsv` (danh sách giftcode) |
| `pet-traits`, `pet-trait-mechanics` (v1, v2) | `traits.csv`, `trait-mechanics.csv`, `taxonomy.csv` |
| `pet-quality-upgrade/*` | các `manifest.json` hiệu ứng nâng cấp phẩm chất |
| `vqsv4-pets/unified-v4-pet-v1` | `pets.tsv`, `evolutions.tsv`, `mutation-recipes.tsv`, `sprites.tsv` |
| `vqsv4-eggs/unified-v4-egg-v1` | `pool.tsv` |
| `pet-growth/unified-pet-growth-v2`, `v3` | **toàn bộ tự do** (chỉ v4/profiles.csv + v4/db.mid bị khoá) |
| `rainbow-pets/unified-rainbow-pet-v1`, `v2` | **toàn bộ tự do** (chỉ v3/pets.tsv bị khoá) |

→ Đây là nơi mod chỉ số quái, tỉ lệ tiến hoá, giá vật phẩm, kỹ năng, AI trận đấu,
giftcode, điểm rơi trứng/pet ngoài bản đồ, v.v. — gần như toàn bộ "số liệu game".

### 2b. Nội dung đã có sẵn pipeline giải mã/đóng gói lại (`app/modules/*`)

Đây là hệ thống mod đã được dựng sẵn từ trước (mỗi thư mục có `manifest.csv`,
`original/` chứa file gốc, `decoded/` chứa bản JSON đã giải mã):

| Module | Số file gốc | Đã decode sẵn | Nội dung |
|---|---|---|---|
| `img` | 308 | 308 | Ảnh giao diện/vật phẩm (PNG) |
| `map` | 102 | 102 | Dữ liệu bản đồ |
| `spr` | 325 | 0 (chưa decode) | Sprite nhân vật/quái/hiệu ứng |
| `script` | 19 | 15 | Kịch bản `.mid`: hội thoại NPC, hiệu ứng, task, buff/debuff |
| `event` | 16 | 14 | Scene cốt truyện (`scene_0..13`), sự kiện thế giới |
| `ui` | 42 | 42 | Bố cục giao diện |
| `tex` | 25 | 25 | Texture hiệu ứng (lửa, sao...) |
| `mod` | 8 | 8 | Nhạc nền MIDI (`mod_0..6.mid`, `modInfo.mid`) |
| `sound` | 7 | 0 | Âm thanh |
| `logo` | 3 | 2 | Logo/màn hình mở đầu |
| `root_misc` | 51 | 1 | File rải rác ở gốc jar gốc (icon, `.bin`...) |
| `source_code` | 119 | 259 (nhiều bản decode) | Class Java cũ dạng tên rút gọn (`am.class`, `b.class`...) — bản J2ME gốc, không phải bản Rebuild |

Ví dụ: `script/decoded/data__script__npcDialog.mid.json` chứa toàn bộ hội thoại
NPC dạng `"format": "string_matrix"` với text tiếng Việt thuần — sửa trực tiếp
JSON này rồi mã hoá ngược lại `.mid` (theo đúng tool/định dạng team AowVN đã dùng
khi tạo các file `decoded/`) là cách nhanh nhất để sửa lời thoại, không đụng
tới Java source, không đụng tới integrity guard.

Lưu ý: các file `.mid`/`.mib` này **không phải mã hoá** — chỉ là định dạng
đóng gói nhị phân riêng của engine game gốc (dữ liệu J2ME AowVN), không có
cipher nào áp lên chúng (đã xác nhận ở mục 1).

### 2c. Toàn bộ 488 class Java đã decompile trong `java-src/`

Ngoại trừ 2 file bị khoá hash (`VqsvSourceStoryState.java`,
`OfficialStarterPetDefinition.java` — vẫn sửa được, chỉ cần cập nhật lại hash),
**tất cả** class còn lại (battle, gameplay, pet, quest, ui, render, audio,
inventory, progression, cutscene, world, charm, fashion, session...) có thể
sửa logic tự do và build lại bằng `rebuild.sh` mà không đụng tới integrity guard.

## 3. Quy trình mod hiện có (đã dựng sẵn, không cần tạo lại)

```
./rebuild.sh vqsv/battle/BattleActionEngine.java [...]   # compile + vá vào bản .modded.jar
  → app/jar-extracted/install-modded.sh                  # cài bản vá vào chỗ game chạy (tự backup .orig)
  → app/jar-extracted/restore-original.sh                # khôi phục bản gốc nếu cần
```

- `rebuild.sh` không bao giờ ghi đè jar gốc, luôn copy ra
  `vqsv-liet-hoa-rebuild.modded.jar` rồi vá class vào bản copy.
- Nếu sửa 1 trong 5 mục ở mục 1a: phải tính lại SHA-256 của file/class đó,
  sửa `TRUSTED_ENTRIES` trong `ClientIntegrityGuard.java`, rồi build lại **cả
  `ClientIntegrityGuard.java`** cùng với file vừa sửa trong cùng lệnh `rebuild.sh`.
- Yêu cầu JDK 26 (`~/.jdks/jdk-26.0.2+10`) vì jar gốc dùng class file version 70.

## 4. Mod trực tiếp file save (tiền, huy hiệu)

Đã viết sẵn tool `exe/VQSV Liet Hoa Rebuild/tools/AddCurrency.java` (+ `.class`
đã compile bằng JDK 26) và launcher `exe/VQSV Liet Hoa Rebuild/add_currency.bat`
(chạy y hệt kiểu `run.bat`). Tool tự chép lại logic AES-GCM của
`SaveEnvelopeCodec` (không cần classpath tới jar gốc) để giải mã save, cộng
thêm `sourceMoney`/`sourceBadges`, mã hoá lại, backup bản cũ thành
`vqsv_autosave.properties.premod.bak`. Mặc định mỗi lần chạy: +1.000.000 tiền,
+10.000 huy hiệu; có thể truyền tham số `add_currency.bat <moneyDelta>
<badgeDelta> [duongDanSave]` để tuỳ chỉnh. Đã test round-trip logic OK.
Nhớ tắt game trước khi chạy tool để tránh autosave ghi đè ngược lại.

## 5. Tóm tắt nhanh

- **Bị khoá (5 mục, cần tính lại hash nếu sửa):** `pet-growth-v4/profiles.csv`,
  `pet-growth-v4/db.mid`, `rainbow-pet-v3/pets.tsv`, `VqsvSourceStoryState.class`,
  `OfficialStarterPetDefinition.class`.
- **Mã hoá thật (AES-GCM):** chỉ file save của người chơi (`SaveEnvelopeCodec`),
  không liên quan nội dung game.
- **Mọi thứ khác** — toàn bộ text/hội thoại, ảnh, sprite, âm thanh, nhạc,
  bản đồ, UI, gần hết dữ liệu số liệu (item/skill/evolution/badge/fashion/
  battle-ai/giftcode/pet ngoài 3 file trên), và gần hết class Java (486/488) —
  **không có khoá gì cả**, mod thoải mái qua pipeline `modules/*` (decode → sửa
  JSON → đóng gói lại) hoặc qua `rebuild.sh` (sửa `.java` → compile → vá jar).

## 6. Các lệnh hay dùng (đã test trên Linux/Ubuntu)

Bắt buộc dùng đúng JDK 26 đã cài sẵn cho mọi lệnh `java`/`javac` dưới đây —
`java` mặc định trên PATH của máy là Java 8 cũ, sẽ báo lỗi
`UnsupportedClassVersionError` (class file version 70 vs 52):

```
~/.jdks/jdk-26.0.2+10/bin/java
~/.jdks/jdk-26.0.2+10/bin/javac
```

### Mở game (KHÔNG dùng Wine/.exe)

Wine 5.0 cài sẵn trên máy bị lỗi vòng lặp vô hạn khi load `winex11.drv`
("Maximum number of clients reached"), treo cả X server. Luôn mở game bằng
JDK native, dùng script có sẵn ở gốc repo:

```bash
./run-game.sh
```

Script tự ưu tiên chạy `app/vqsv-liet-hoa-rebuild.modded.jar` nếu đã build,
không thì chạy jar gốc. Tương đương chạy tay:

```bash
cd "exe/VQSV Liet Hoa Rebuild"
~/.jdks/jdk-26.0.2+10/bin/java -Dvqsv.modules="$PWD/app/modules" \
    -cp app/vqsv-liet-hoa-rebuild.modded.jar vqsv.Main
```

Save mặc định trên Linux (không có `APPDATA`) nằm ở:
`~/.vqsv-liet-hoa-rebuild/save/vqsv_autosave.properties`

### Build lại sau khi sửa `.java` (`vqsv/**/*.java` trong `java-src/`)

```bash
./rebuild.sh vqsv/game/DesktopCloudSaveSession.java vqsv/core/GameApp.java
```

→ vá vào `app/vqsv-liet-hoa-rebuild.modded.jar` (không đụng jar gốc). Cài đè
vào chỗ game thật chạy (có backup `.jar.orig`) bằng:

```bash
"exe/VQSV Liet Hoa Rebuild/app/jar-extracted/install-modded.sh"
```

Khôi phục bản gốc: `"exe/VQSV Liet Hoa Rebuild/app/jar-extracted/restore-original.sh"`

**Đã vá sẵn 2 chỗ** (không còn màn đăng nhập cloud, không còn sync lên web):
- `vqsv/game/DesktopCloudSaveSession.java` → `afterLocalSave()` no-op, không
  bao giờ upload save lên `hoisinhvqsv.pages.dev` nữa.
- `vqsv/core/GameApp.java` → bỏ nhánh hiển thị `DesktopCloudSaveState` (màn
  đăng nhập/chọn save cloud), luôn `selectLocal()` rồi vào thẳng `BootFlowState`.

### Sửa save (compile 1 lần, chạy nhiều lần)

Compile lại sau khi sửa tool trong `tools/`:

```bash
cd "exe/VQSV Liet Hoa Rebuild/tools"
~/.jdks/jdk-26.0.2+10/bin/javac -encoding UTF-8 AddCurrency.java AddItems.java DumpSave.java
```

**Cộng tiền / huy hiệu** (`sourceMoney`/`sourceBadges`, mặc định +1.000.000 tiền
+10.000 huy hiệu, có thể truyền tham số):

```bash
~/.jdks/jdk-26.0.2+10/bin/java -cp "exe/VQSV Liet Hoa Rebuild/tools" AddCurrency [moneyDelta] [badgeDelta]
```

**Cộng số lượng item** (18 item loại BAG: bóng bắt/thuốc hồi phục/item nhiệm
vụ, mặc định +100 mỗi item, tự ghi kết quả ra `tools/item-check.txt` mỗi lần
chạy):

```bash
~/.jdks/jdk-26.0.2+10/bin/java -cp "exe/VQSV Liet Hoa Rebuild/tools" AddItems [soLuongCongThem]
```

**Xem đúng nội dung save** (giải mã CHỈ ĐỂ ĐỌC, không sửa gì, ghi ra
`tools/save-decoded.txt` — không mở trực tiếp `vqsv_autosave.properties` bằng
text editor vì file đó mã hoá AES-GCM, sẽ chỉ thấy ký tự loạn):

```bash
~/.jdks/jdk-26.0.2+10/bin/java -cp "exe/VQSV Liet Hoa Rebuild/tools" DumpSave
```

Cả `AddCurrency` và `AddItems` đều tự backup save trước khi sửa thành
`vqsv_autosave.properties.premod.bak` — nhưng backup này **bị ghi đè mỗi lần
chạy lại**, chỉ giữ được đúng 1 bước lùi gần nhất, không phải lịch sử đầy đủ.

Trên Windows dùng bản `.bat` tương ứng (`add_currency.bat`, `add_items.bat`)
thay vì gọi `java` trực tiếp — tự tìm `runtime\bin\java.exe` đóng gói sẵn.

### Sửa resource dạng data (TSV/JSON...) — KHÔNG cần compile, ví dụ giftcode

Khác voi sửa `.java` (phải qua `rebuild.sh` + `javac`), các file data thuần
(TSV/JSON/CSV...) trong `jar-extracted/` chỉ cần patch thẳng vào jar bằng
`jar --update`, không cần JDK biên dịch gì cả. Nhưng **bắt buộc phải patch
vào jar** — sửa file trong `jar-extracted/` không tự có hiệu lực, vì đó chỉ
là bản giải nén để xem/sửa; game thực sự đọc data này như 1 resource đóng
gói bên trong file `.jar` (qua `getResourceAsStream`), không đọc file rời
trên ổ đĩa.

Ví dụ cụ thể — giftcode: catalog đang **active** (đường dẫn tuyệt đối) là

```
/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app/jar-extracted/vqsv/data/unified/giftcodes/giftcodes-v8/catalog.tsv
```

(hard-code trong
`/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app/jar-extracted/java-src/vqsv/game/GiftCodeCatalog.java`
dòng 26, biến `ROOT`). Các thư mục `giftcodes-v2` đến `giftcodes-v7` cùng cấp
là data cũ, KHÔNG được game đọc.

Cột trong `catalog.tsv` (thứ tự đúng, cách nhau bằng tab):
`code, active, min_task, max_task, min_badges, required_events,
forbidden_events, starts_at_epoch_millis, expires_at_epoch_millis, money,
badges, bag_items, materials, special_rewards, progression_badges,
description`.

Quy trình thêm/sửa 1 giftcode:

1. Sửa file TSV ở đường dẫn tuyệt đối phía trên (thêm dòng mới hoặc sửa dòng
   có sẵn, đủ 16 cột).
2. Nếu chưa có bản modded jar thì tạo trước:
   ```bash
   cp "/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app/vqsv-liet-hoa-rebuild.jar" \
      "/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app/vqsv-liet-hoa-rebuild.modded.jar"
   ```
3. Patch file TSV đã sửa vào modded jar (không cần `javac`):
   ```bash
   cd "/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app/jar-extracted"
   ~/.jdks/jdk-26.0.2+10/bin/jar --update \
       --file="/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app/vqsv-liet-hoa-rebuild.modded.jar" \
       vqsv/data/unified/giftcodes/giftcodes-v8/catalog.tsv
   ```
4. Mở lại game bằng `/home/bss/Atk/VQSV_FIX_2.7/run-game.sh` (tự ưu tiên
   `vqsv-liet-hoa-rebuild.modded.jar`), nhập code y hệt code thường.

Cách patch `jar --update` này áp dụng được cho MỌI resource data khác trong
`jar-extracted/` (item, skill, evolution, badge, fashion, battle-ai, world
acquisition, pet-trait... xem mục 2a phía trên) — không riêng gì giftcode,
miễn không phải 1 trong 5 mục bị khoá hash ở mục 1a.

Logic điều kiện/thưởng của giftcode được `GiftCodeCatalog.java` đọc và
`GiftCodeService.java` áp dụng khi người chơi nhập code (kiểm tra
`min_task`/`max_task`/`required_events`/`forbidden_events`, rồi cộng
`money`/`badges`/`bag_items`/`materials`/`special_rewards`).
