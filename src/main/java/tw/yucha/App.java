package tw.yucha;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.util.List;

/** 嶼茶門市點餐。畫面由 JavaFX 建立，計價與驗證交給 Order。 */
public class App extends Application {
    private final Order order = new Order();
    private final StackPane root = new StackPane();
    private final BorderPane counter = new BorderPane();
    private final VBox lines = new VBox(0);
    private final TilePane menu = new TilePane(16, 16);
    private final Label number = label("", "ticket");
    private final Label cups = label("", "muted");
    private final Label subtotal = label("", "amount");
    private final Label savings = label("", "saving");
    private final Label total = label("", "price");
    private final CheckBox member = new CheckBox("會員享 9 折");
    private final TextField cash = new TextField();
    private final Label notice = label("", "feedback");
    private final Button clear = button("清空", "quiet", "clear", this::confirmClear);
    private final Button pay = button("確認收款", "primary", "pay", this::checkout);

    private Image drinks;
    private int sequence = 1;
    private StackPane overlay;
    private Runnable closeAction;
    private Button activeFilter;

    @Override
    public void start(Stage stage) {
        drinks = new Image(getClass().getResource("menu.png").toExternalForm());
        counter.setCenter(catalog());
        counter.setRight(basket());
        root.getChildren().add(counter);
        refresh();
        Scene scene = new Scene(root, 1180, 758);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE && overlay != null) closeAction.run();
        });
        stage.setTitle("嶼茶  ·  YU CHA");
        stage.setScene(scene);
        stage.setMinWidth(940);
        stage.setMinHeight(658);
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        stage.setWidth(Math.min(1180, screen.getWidth()));
        stage.setHeight(Math.min(788, screen.getHeight()));
        stage.show();
    }

    private VBox catalog() {
        Label brand = label("嶼茶", "brand");
        SVGPath mark = new SVGPath();
        mark.setContent("M2 30 Q18 23 34 30 Q19 40 2 30 Z "
                + "M3 12 Q19 12 17 26 Q4 25 3 12 Z "
                + "M19 24 Q16 6 35 3 Q35 21 19 24 Z");
        mark.setStyle("-fx-fill:#f1d8a2;");
        HBox head = row(10, mark, brand, label("Y U   C H A", "roman"), spacer(),
                label("●   接單中", "status"));
        head.getStyleClass().add("head");

        HBox filters = row(7, label("本日茶單", "heading"), spacer());
        for (String key : List.of("全部", "原葉茶", "鮮奶系", "果茶")) {
            Button b = new Button(key);
            b.setId("filter" + filters.getChildren().size());
            b.getStyleClass().add("filter");
            b.setOnAction(e -> filter(key, b));
            if (activeFilter == null) filter(key, b);
            filters.getChildren().add(b);
        }
        filters.setPadding(new Insets(20, 28, 17, 28));
        menu.setAlignment(Pos.TOP_CENTER);
        menu.setPrefColumns(3);
        menu.setPadding(new Insets(0, 20, 20, 20));
        ScrollPane scroller = scroll(menu);
        VBox.setVgrow(scroller, Priority.ALWAYS);
        return new VBox(head, filters, scroller);
    }

    private void filter(String key, Button b) {
        if (activeFilter != null) activeFilter.getStyleClass().remove("selected");
        activeFilter = b;
        b.getStyleClass().add("selected");
        menu.getChildren().clear();
        for (Drink d : Drink.MENU) {
            if (key.equals("全部") || d.category().equals(key)) menu.getChildren().add(card(d));
        }
    }

    private Button card(Drink d) {
        Label plus = label("+", "plus");
        VBox name = new VBox(2, label(d.name(), "product"), label("NT$ " + d.price(), "menuPrice"));
        HBox foot = row(0, name, spacer(), plus);
        foot.setPadding(new Insets(9, 13, 11, 14));
        VBox block = new VBox(photo(d, 226, 201, 13), foot);
        Button b = button("", "card", "drink" + d.picture(), () -> choose(d, null));
        b.setGraphic(block);
        b.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        b.setAccessibleText(d.name() + "，中杯 " + d.price() + " 元，點選客製");
        return b;
    }

    // 圖集固定為三欄兩列。用除法取列、餘數取欄，避免重複下載或讀取圖片。
    private ImageView photo(Drink d, int width, int height, int corner) {
        double side = drinks.getWidth() / 3;
        double h = side * height / width;
        int index = d.picture();
        ImageView img = new ImageView(drinks);
        img.setViewport(new Rectangle2D((index % 3) * side + 1, (index / 3) * side + (side - h) / 2 + 1,
                side - 2, h - 2));
        img.setFitWidth(width);
        img.setFitHeight(height);
        img.setSmooth(true);
        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(corner * 2);
        clip.setArcHeight(corner * 2);
        img.setClip(clip);
        return img;
    }

    private VBox basket() {
        VBox side = new VBox(0);
        side.getStyleClass().add("basket");
        side.setMinWidth(388);
        side.setPrefWidth(388);
        side.setMaxWidth(388);
        HBox head = row(10, label("本筆訂單", "heading"), number, spacer(), clear);
        head.setPadding(new Insets(0, 0, 19, 0));
        lines.setFillWidth(true);
        ScrollPane cart = scroll(lines);
        cart.setMinHeight(114);
        cart.setFitToHeight(true);
        VBox.setVgrow(cart, Priority.ALWAYS);
        member.setId("member");
        member.setOnAction(e -> {
            order.setMember(member.isSelected());
            refresh();
        });
        HBox benefit = row(5, member, spacer(), savings);
        benefit.getStyleClass().add("benefit");
        cash.setPromptText("輸入實收金額");
        cash.setId("cash");
        cash.setPrefColumnCount(7);
        HBox.setHgrow(cash, Priority.ALWAYS);
        cash.setOnAction(e -> checkout());
        cash.textProperty().addListener((obs, before, after) -> feedback(false));
        Button exact = button("剛好", "exact", "exact", () -> cash.setText("" + order.total()));
        exact.disableProperty().bind(cash.disableProperty());
        HBox input = row(8, label("現金", "body"), cash, exact);
        pay.setMaxWidth(Double.MAX_VALUE);
        notice.setMinHeight(30);
        VBox totals = new VBox(12, row(6, cups, spacer(), subtotal), benefit,
                row(5, label("應收金額", "product"), spacer(), total), input);
        totals.setPadding(new Insets(17, 0, 0, 0));
        side.getChildren().addAll(head, new Separator(), cart, new Separator(), totals, notice, pay);
        return side;
    }

    private void refresh() {
        number.setText(String.format("A%03d", sequence));
        lines.getChildren().clear();
        boolean empty = order.items().isEmpty();
        if (empty) {
            SVGPath cup = new SVGPath();
            cup.setContent("M4 14 L45 14 M9 19 L14 54 L35 54 L40 19 M26 13 L31 1 L41 1 "
                    + "M12 32 Q18 27 24 32 T37 32");
            cup.setStyle("-fx-fill:transparent;-fx-stroke:#8ba89e;-fx-stroke-width:2.6;-fx-stroke-line-cap:round;");
            VBox prompt = new VBox(10, cup, label("還沒有飲品", "empty"), label("點選茶單，調整甜度與冰量", "muted"));
            prompt.setAlignment(Pos.CENTER);
            VBox.setVgrow(prompt, Priority.ALWAYS);
            lines.getChildren().add(prompt);
        }
        for (OrderItem item : order.items()) lines.getChildren().add(cartLine(item));
        clear.setDisable(empty);
        member.setDisable(empty);
        member.setSelected(order.isMember());
        cups.setText("小計   ·   " + order.cups() + " 杯");
        subtotal.setText("NT$ " + order.subtotal());
        savings.setText(order.isMember() ? "− NT$ " + (order.subtotal() - order.total()) : "");
        total.setText("NT$ " + order.total());
        cash.clear();
        cash.setDisable(empty);
        pay.setDisable(empty);
        feedback(false);
    }


    private HBox cartLine(OrderItem item) {
        int i = lines.getChildren().size();
        Button edit = button(item.drink().name(), "edit", "edit" + i, () -> choose(item.drink(), item));
        edit.setTooltip(new Tooltip("修改杯型和口味"));
        Button remove = button("刪除", "quiet", "remove" + i, () -> {
            order.remove(item);
            if (order.cups() == 0) order.reset();
            refresh();
        });
        Button minus = button("−", "step", "minus" + i, () -> adjust(item, -1));
        Button plus = button("+", "step", "plus" + i, () -> adjust(item, 1));
        minus.setDisable(item.quantity() == 1);
        plus.setDisable(item.quantity() == 99);
        VBox right = new VBox(4,
                row(3, edit, spacer(), label("$" + item.amount(), "amount")),
                label(item.detail(), "detail"),
                row(10, minus, label("" + item.quantity(), "amount"), plus, spacer(), remove));
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox line = row(12, photo(item.drink(), 64, 64, 9), right);
        line.getStyleClass().add("line");
        return line;
    }

    private void adjust(OrderItem item, int delta) {
        order.save(item, item.withQuantity(item.quantity() + delta));
        refresh();
    }

    // 每一列按鈕各使用自己的 ToggleGroup，點已選的選項也不會取消選擇。
    private static final class Options extends VBox {
        private final ToggleGroup group = new ToggleGroup();

        Options(String id, String title, String selected, String... choices) {
            super(7);
            HBox buttons = row(7);
            int i = 0;
            for (String choice : choices) {
                ToggleButton b = new ToggleButton(choice);
                b.setId(id + i++);
                b.getStyleClass().add("choice");
                b.setToggleGroup(group);
                b.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(b, Priority.ALWAYS);
                if (choice.equals(selected)) b.setSelected(true);
                buttons.getChildren().add(b);
            }
            group.selectedToggleProperty().addListener((obs, old, current) -> {
                if (current == null && old != null) old.setSelected(true);
            });
            getChildren().addAll(label(title, "fieldTitle"), buttons);
        }

        String value() {
            return ((ToggleButton) group.getSelectedToggle()).getText();
        }
    }

    private void choose(Drink d, OrderItem original) {
        boolean editing = original != null;
        OrderItem initial = editing ? original : new OrderItem(d, false, "微糖", "少冰", "不加料", 1);
        Options size = new Options("size", "杯型", initial.large() ? "大杯 +10" : "中杯", "中杯", "大杯 +10");
        Options sugar = new Options("sugar", "甜度", initial.sugar(), "無糖", "微糖", "半糖", "正常糖");
        Options ice = new Options("ice", "冰量", initial.ice(), "去冰", "微冰", "少冰", "正常冰");
        Options topping = new Options("extra", "加料   ·   每份加 10 元", initial.topping(),
                "不加料", "珍珠", "椰果", "茶凍");
        Label qty = label("" + initial.quantity(), "product");
        Label error = label("", "error");
        Button save = button("", "primary", "save", () -> {});
        save.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(save, Priority.ALWAYS);
        Button less = button("−", "step", "less", () -> {});
        Button more = button("+", "step", "more", () -> {});
        java.util.function.Supplier<OrderItem> selected = () ->
                new OrderItem(d, size.value().startsWith("大杯"), sugar.value(), ice.value(),
                        topping.value(), Integer.parseInt(qty.getText()));
        Runnable update = () -> {
            OrderItem current = selected.get();
            less.setDisable(current.quantity() <= 1);
            more.setDisable(current.quantity() >= 99);
            error.setText("");
            save.setText((editing ? "儲存變更" : "加入訂單") + "   ·   NT$ " + current.amount());
        };
        less.setOnAction(e -> { qty.setText("" + (selected.get().quantity() - 1)); update.run(); });
        more.setOnAction(e -> { qty.setText("" + (selected.get().quantity() + 1)); update.run(); });
        for (Options set : List.of(size, sugar, ice, topping)) {
            set.group.selectedToggleProperty().addListener((obs, old, current) -> {
                if (current != null) update.run();
            });
        }
        save.setOnAction(e -> {
            try {
                order.save(original, selected.get());
                hide();
                refresh();
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        });
        update.run();
        Button cancel = button("取消", "quiet", "cancel", this::hide);
        VBox choices = new VBox(14, row(10, label("客製口味", "heading"), spacer(), cancel),
                size, sugar, ice, topping, error, row(12, less, qty, more, save));
        choices.setPrefWidth(380);
        VBox product = new VBox(11, photo(d, 230, 230, 13), label(d.category(), "tag"),
                label(d.name(), "heading"), label("中杯  NT$ " + d.price(), "muted"));
        product.setAlignment(Pos.CENTER_LEFT);
        HBox box = row(30, product, choices);
        box.getStyleClass().add("modal");
        show(box, this::hide);
    }

    private void feedback(boolean required) {
        notice.setText("");
        notice.getStyleClass().remove("error");
        if (!required && cash.getText().isBlank()) return;
        try {
            notice.setText("找零  NT$ " + order.change(cash.getText()));
        } catch (IllegalArgumentException ex) {
            notice.setText(ex.getMessage());
            notice.getStyleClass().add("error");
        }
    }

    private void checkout() {
        if (overlay != null) return;
        int change;
        try {
            change = order.change(cash.getText());
        } catch (IllegalArgumentException ex) {
            feedback(true);
            cash.requestFocus();
            cash.selectAll();
            return;
        }
        VBox receipt = new VBox(8);
        for (OrderItem item : order.items()) {
            receipt.getChildren().addAll(row(8, label(item.drink().name() + " × " + item.quantity(), "body"),
                    spacer(), label("$" + item.amount(), "amount")), label(item.detail(), "detail"));
        }
        ScrollPane scroll = scroll(receipt);
        scroll.setPrefHeight(Math.min(184, 60 * order.items().size() + 6));
        Button next = button("下一筆訂單", "primary", "next", this::hide);
        next.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(14, row(8, label("收款完成", "heading"), spacer(), label(number.getText(), "ticket")),
                label("嶼茶  /  共 " + order.cups() + " 杯", "muted"), new Separator(), scroll, new Separator(),
                row(9, label("小計", "body"), spacer(), label(subtotal.getText(), "amount")));
        if (member.isSelected()) box.getChildren().add(row(8, label("會員優惠", "body"), spacer(),
                label(savings.getText(), "saving")));
        box.getChildren().addAll(row(8, label("應收", "body"), spacer(), label(total.getText(), "amount")),
                row(8, label("實收", "body"), spacer(), label("NT$ " + (change + order.total()), "amount")),
                row(8, label("找零", "product"), spacer(), label("NT$ " + change, "price")), next);
        box.getStyleClass().add("modal");
        box.setPrefWidth(404);
        show(box, this::hide);
        order.reset();
        sequence++;
        refresh();
    }

    private void confirmClear() {
        Button yes = button("確定清空", "primary", "confirm", () -> {
            order.reset();
            refresh();
            hide();
        });
        VBox box = new VBox(20, label("要清空這筆訂單嗎？", "heading"),
                label("將移除已選的 " + order.cups() + " 杯飲品與折扣。", "body"),
                row(12, button("保留訂單", "quiet", "cancel", this::hide), spacer(), yes));
        box.setPrefWidth(375);
        box.getStyleClass().add("modal");
        show(box, this::hide);
    }

    private void show(Region box, Runnable onEscape) {
        counter.setDisable(true);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        overlay = new StackPane(box);
        overlay.getStyleClass().add("backdrop");
        closeAction = onEscape;
        root.getChildren().add(overlay);
        overlay.requestFocus();
    }

    private void hide() {
        root.getChildren().remove(overlay);
        overlay = null;
        counter.setDisable(false);
    }

    private static HBox row(int space, Node... nodes) {
        HBox line = new HBox(space, nodes);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    private static Region spacer() {
        Region empty = new Region();
        HBox.setHgrow(empty, Priority.ALWAYS);
        return empty;
    }

    private static Label label(String text, String style) {
        Label value = new Label(text);
        value.getStyleClass().add(style);
        return value;
    }

    private static Button button(String text, String style, String id, Runnable action) {
        Button b = new Button(text);
        b.setId(id);
        b.getStyleClass().add(style);
        b.setOnAction(e -> action.run());
        return b;
    }

    private static ScrollPane scroll(Region content) {
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        pane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pane.setPannable(true);
        return pane;
    }

    public static void main(String[] args) { launch(args); }
}
