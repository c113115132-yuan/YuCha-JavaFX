# 嶼茶 YU CHA｜JavaFX 飲料點餐系統

一個給手搖飲店櫃檯使用的桌面程式。左邊挑飲品，右邊核對每杯口味與金額。客人臨時改口味，點訂單裡的品名就能修改。

## 操作影片

[觀看或下載 1 分 33 秒操作示範（MP4）](https://raw.githubusercontent.com/c113115132-yuan/YuCha-JavaFX/main/docs/demo.mp4) · [影片檔案頁](docs/demo.mp4)

影片以程式實際執行的畫面逐步示範。先點三杯飲料，再測試文字誤輸、現金不足、結帳找零和下一張訂單。若瀏覽器直接下載影片，請開啟下載的 MP4。

## 執行畫面

![點餐主畫面，六款飲料與空訂單](screenshots/main.png)

| 自訂口味 | 核對訂單 |
| --- | --- |
| ![大杯半糖去冰，加茶凍，共兩杯](screenshots/customize.png) | ![三杯共 245 元，會員價 221 元](screenshots/order.png) |
| **輸入錯誤**　輸入 abc 時保留訂單，顯示紅字。 | **收款完成**　收 500 元，找 279 元。 |
| ![金額欄輸入文字出現錯誤提示](screenshots/error.png) | ![A001 收據列出優惠、應收、實收與找零](screenshots/receipt.png) |

## 功能

- **選茶與客製**　六款飲料可依原葉茶、鮮奶系與果茶篩選。杯型、甜度、冰量、加料分開選，大杯和加料各加 10 元。
- **改單與合併**　相同飲品且配方相同才合併，每種配方限 1～99 杯。可改口味、增減、刪除單列，清空前會再次確認。
- **會員價**　整筆小計打九折，四捨五入到元。變動訂單後清掉先前的實收金額，防止沿用舊金額。
- **現金收款**　可按「剛好」直接填入應收，或輸入 1～6 位整數。留白、文字、負數、小數及金額不足都會提示，修正後可繼續操作。
- **收據**　按「確認收款」或在金額欄按 Enter 完成。收據保留本筆品項、數量、優惠與找零，下一張訂單自動編號。Esc 可關閉彈出視窗。

本程式模擬單機櫃檯，沒有串接金流或資料庫。關閉程式後不保存交易，重新啟動會從 A001 開始。

## 執行方式

使用 JDK 17 以上、Maven 和 JavaFX 21.0.9。首次執行需連網，Maven 會依作業系統取得 JavaFX。

1. 下載並解壓縮專案，或使用 Git 複製此倉庫。
2. 在 Apache NetBeans 選 **File → Open Project**，選取含有 `pom.xml` 的資料夾。
3. 右鍵點專案，選 **Run**。也可以在專案根目錄執行 `mvn clean javafx:run`。

### 試一筆訂單

| 步驟 | 預期畫面 |
| --- | --- |
| 抹茶歐蕾大杯、半糖、去冰、加茶凍，兩杯 | (75 + 10 + 10) × 2 = 190 元 |
| 加一杯中杯白桃青茶，點品名改成無糖、微冰 | 三杯共 245 元 |
| 勾選會員 | 245 × 0.9 = 220.5，應收 221 元 |
| 分別輸入 `abc`、`100` | 先提示整數格式，再提示還差 121 元 |
| 改成 `500` 並結帳 | 找零 279 元，下一張單號 A002 |

## 程式架構

| 檔案 | 負責內容 |
| --- | --- |
| [App.java](src/main/java/tw/yucha/App.java) | 用 JavaFX 建立畫面。BorderPane 分出茶單和訂單，TilePane 排飲料卡，StackPane 疊放客製與收據。按鈕、CheckBox、TextField 分別處理點餐、折扣和收款。 |
| [Drink.java](src/main/java/tw/yucha/Drink.java) | 定義每款飲料的圖號、品名、分類和價格。 |
| [OrderItem.java](src/main/java/tw/yucha/OrderItem.java) | 保存單列配方和杯數，計算單價與該列金額。 |
| [Order.java](src/main/java/tw/yucha/Order.java) | 管理整張訂單，負責合併、會員折扣、金額檢查與找零。 |
| [style.css](src/main/resources/tw/yucha/style.css) 與 [menu.png](src/main/resources/tw/yucha/menu.png) | 外部樣式與六款茶飲圖集。程式依圖號裁切顯示，啟動後不需上網抓圖。 |

[程式導讀與驗證方法](docs/GUIDE.md) · [AI 協作及圖片來源](docs/AI.md)

## 作者

資管系三年級・謝宇安
