package com.bengkel;

import com.bengkel.Class.Bermesin;
import com.bengkel.Class.Karyawan.Mekanik;
import com.bengkel.Class.Karyawan.User;
import com.bengkel.Class.KendaraanPelanggan.JenisKendaraan;
import com.bengkel.Class.KendaraanPelanggan.Kendaraan;
import com.bengkel.Class.KendaraanPelanggan.Pelanggan;
import com.bengkel.Enums.StatusKendaraan;
import com.bengkel.Enums.StatusMekanik;
import com.bengkel.MasterData.DataKaryawan;
import com.bengkel.MasterData.DataKendaraanPelanggan;
import com.bengkel.MasterData.DataTransaksi;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import java.time.Year;

public class MainApp extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Sistem Manajemen Bengkel");
        showLogin();
        stage.show();
    }

    private void setStatus(Label label, String text, boolean ok) {
        label.setStyle(ok ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        label.setText(text);
    }

    // ===================== LOGIN =====================
    private void showLogin() {
        Label title = new Label("SISTEM MANAJEMEN BENGKEL - LOGIN");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField tfLogin = new TextField();
        tfLogin.setPromptText("ID/Username User");

        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password");

        Label status = new Label();
        status.setStyle("-fx-text-fill: red;");

        Button btnLogin = new Button("Login");
        Button btnExit = new Button("Keluar");

        Runnable doLogin = () -> {
            String input = tfLogin.getText().trim();
            String pass = pfPass.getText().trim();

            if (input.isEmpty() || pass.isEmpty()) {
                status.setText("ID/Username dan Password harus diisi.");
                return;
            }

            User user = Main.login(input, pass);
            if (user == null) {
                status.setText("ID/Username atau Password salah.");
                pfPass.clear();
            } else if (user.isAdmin()) {
                menuAdmin(user);
            } else {
                menuPetugas(user);
            }
        };

        btnLogin.setOnAction(e -> doLogin.run());
        pfPass.setOnAction(e -> doLogin.run()); // teken Enter di kolom password
        btnExit.setOnAction(e -> stage.close());

        HBox buttons = new HBox(10, btnLogin, btnExit);
        buttons.setAlignment(Pos.CENTER);

        VBox root = new VBox(10, title, tfLogin, pfPass, buttons, status);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root, 400, 280));
    }

    // ===================== MENU PETUGAS =====================
    private void menuPetugas(User user) {
        Label info = new Label("Selamat datang, " + user.getUsername() + ".\nHak Akses: Petugas / Staff");
        info.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Button btnTabelMekanik = new Button("Tabel Mekanik");
        Button btnTabelPelanggan = new Button("Tabel Pelanggan");
        Button btnTabelKendaraan = new Button("Tabel Kendaraan");
        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(e -> showLogin());
        btnTabelMekanik.setOnAction(e -> showTabelMekanik(user));
        btnTabelPelanggan.setOnAction(e -> showTabelPelanggan(user));
        btnTabelKendaraan.setOnAction(e -> ShowTabelKendaraan(user));

        VBox root = new VBox(15, info, btnTabelMekanik, btnTabelPelanggan, btnTabelKendaraan, btnLogout);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root, 450, 250));
    }

    // ===================== MENU ADMIN =====================
    private void menuAdmin(User admin) {
        Label header = new Label("Menu Admin - " + admin.getUsername());
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Button btnTabelUsers = new Button("Tabel Users");
        Button btnTabelMekanik = new Button("Tabel Mekanik");
        Button btnTabelPelanggan = new Button("Tabel Pelanggan");
        Button btnTabelKendaraan = new Button("Tabel Kendaraan");
        Button btnLogout = new Button("Logout");
        Label status = new Label();

        btnTabelUsers.setOnAction(e -> ShowTabelUsers(admin));
        btnTabelMekanik.setOnAction(e -> showTabelMekanik(admin));
        btnTabelPelanggan.setOnAction(e -> showTabelPelanggan(admin));
        btnTabelKendaraan.setOnAction(e -> ShowTabelKendaraan(admin));
        btnLogout.setOnAction(e -> showLogin());

        VBox actions = new VBox(10, header, btnTabelUsers, btnTabelMekanik, btnTabelPelanggan, btnTabelKendaraan, btnLogout, status);
        actions.setPadding(new Insets(10, 0, 0, 0));
        actions.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(actions, 400, 280));
    }

    private void ShowTabelUsers(User admin) {
        Label header = new Label("Tabel Users - " + admin.getUsername());
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        // --- Tabel user ---
        TableView<User> table = new TableView<>();

        TableColumn<User, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        TableColumn<User, String> colNama = new TableColumn<>("Username");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));

        TableColumn<User, String> colAdmin = new TableColumn<>("Admin");
        colAdmin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAdmin() ? "Ya" : "Tidak"));

        table.getColumns().addAll(colId, colNama, colAdmin);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable refresh = () -> {
            Main.staticUsersList = DataKaryawan.getAllUsers();
            table.setItems(FXCollections.observableArrayList(Main.staticUsersList));
        };
        refresh.run();

        // --- Form insert user ---
        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama user");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password");
        CheckBox cbAdmin = new CheckBox("Admin");
        Button btnTambah = new Button("Tambah User");

        Label status = new Label();

        btnTambah.setOnAction(e -> {
            String nama = tfNama.getText().trim();
            String pass = pfPass.getText().trim();

            if (nama.isEmpty() || pass.isEmpty()) {
                setStatus(status, "Nama dan password tidak boleh kosong.", false);
                return;
            }

            DataKaryawan.insertUser(nama, pass, cbAdmin.isSelected());
            refresh.run();

            tfNama.clear();
            pfPass.clear();
            cbAdmin.setSelected(false);
            setStatus(status, "Perintah Insert User dijalankan untuk '" + nama + "'.", true);
        });

        HBox form = new HBox(10, tfNama, pfPass, cbAdmin, btnTambah);
        form.setAlignment(Pos.CENTER_LEFT);

        // --- Tombol delete / refresh / logout ---
        Button btnHapus = new Button("Hapus User Terpilih");
        Button btnRefresh = new Button("Refresh");
        Button btnMenu = new Button("Menu");

        btnHapus.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(status, "Pilih user di tabel terlebih dahulu.", false);
                return;
            }

            String selectedId = String.valueOf(selected.getId());
            if (selectedId.equals(String.valueOf(admin.getId()))) {
                setStatus(status, "Tidak dapat Delete user aktif.", false);
                return;
            }
            String selectedUsername = String.valueOf(selected.getUsername());
            if (selectedUsername.equals(String.valueOf("Admin1")) && selectedId.equals(String.valueOf("20326491"))) {
                setStatus(status, "Tidak dapat Delete user Admin1.", false);
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Hapus user '" + selected.getUsername() + "'?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    DataKaryawan.deleteUser(selectedId);
                    refresh.run();
                    setStatus(status, "Perintah Delete User dijalankan untuk '" + selected.getUsername() + "'.", true);
                }
            });
        });

        btnRefresh.setOnAction(e -> {
            refresh.run();
            setStatus(status, "Data user diperbarui.", true);
        });

        btnMenu.setOnAction(e -> menuAdmin(admin));

        HBox actions = new HBox(10, btnHapus, btnRefresh, btnMenu);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox bottom = new VBox(10, new Label("Insert User Baru:"), form, actions, status);
        bottom.setPadding(new Insets(10, 0, 0, 0));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 10, 0));
        root.setCenter(table);
        root.setBottom(bottom);

        stage.setScene(new Scene(root, 650, 480));
    }

    private void showTabelMekanik(User user) {
        Label header = new Label("Tabel Mekanik - " + user.getUsername());
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        // --- Tabel mekanik ---
        TableView<Mekanik> table = new TableView<>();

        TableColumn<Mekanik, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        TableColumn<Mekanik, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));

        TableColumn<Mekanik, String> colStatus= new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().toString()));

        table.getColumns().addAll(colId, colNama, colStatus);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable refresh = () -> {
            Main.staticMekanikList = DataKaryawan.getAllMekanik();
            table.setItems(FXCollections.observableArrayList(Main.staticMekanikList));
        };
        refresh.run();

        // --- Form insert mekanik ---
        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama mekanik");
        Button btnTambah = new Button("Tambah Mekanik");

        Label status = new Label();

        btnTambah.setOnAction(e -> {
            String nama = tfNama.getText().trim();

            if (nama.isEmpty()) {
                setStatus(status, "Nama tidak boleh kosong.", false);
                return;
            }

            DataKaryawan.insertMekanik(nama);
            tfNama.clear();
            setStatus(status, "Perintah Insert Mekanik dijalankan untuk '" + nama + "'.", true);
        });

        HBox form = new HBox(10, tfNama, btnTambah);
        form.setAlignment(Pos.CENTER_LEFT);

        // --- Tombol delete / refresh / menu ---
        Button btnHapus = new Button("Hapus Mekanik Terpilih");
        Button btnRefresh = new Button("Refresh");
        Button btnMenu = new Button("Menu");

        btnHapus.setOnAction(e -> {
            Mekanik selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(status, "Pilih mekanik di tabel terlebih dahulu.", false);
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus mekanik '" + selected.getNama() + "'?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    DataKaryawan.deleteMekanik(selected.getId());
                    refresh.run();
                    setStatus(status, "Perintah Delete Mekanik dijalankan untuk '" + selected.getNama() + "'.", true);
                }
            });
        });

        btnRefresh.setOnAction(e -> {
            refresh.run();
            setStatus(status, "Data mekanik diperbarui.", true);
        });

        btnMenu.setOnAction(e -> { if(user.isAdmin()) menuAdmin(user); else menuPetugas(user); });

        HBox actions = new HBox(10, btnHapus, btnRefresh, btnMenu);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox bottom = new VBox(10, new Label("Insert Mekanik Baru:"), form, actions, status);
        bottom.setPadding(new Insets(10, 0, 0, 0));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 10, 0));
        root.setCenter(table);
        root.setBottom(bottom);

        stage.setScene(new Scene(root, 650, 480));

    }

    private void showTabelPelanggan(User user) {
        Label header = new Label("Tabel Pelanggan - " + user.getUsername());
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        // --- Tabel pelanggan ---
        TableView<Pelanggan> table = new TableView<>();

        TableColumn<Pelanggan, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        TableColumn<Pelanggan, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));

        TableColumn<Pelanggan, String> colIsMember = new TableColumn<>("Member");
        colIsMember.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isMember() ? "Ya" : "Tidak"));

        table.getColumns().addAll(colId, colNama, colIsMember);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable refresh = () -> {
            Main.staticPelangganList = DataKendaraanPelanggan.getAllPelanggan();
            table.setItems(FXCollections.observableArrayList(Main.staticPelangganList));
        };
        refresh.run();

        // --- Form insert pelanggan ---
        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama pelanggan");
        CheckBox cbMember = new CheckBox("Member");
        Button btnTambah = new Button("Tambah Pelanggan");

        Label status = new Label();

        btnTambah.setOnAction(e -> {
            String nama = tfNama.getText().trim();

            if (nama.isEmpty()) {
                setStatus(status, "Nama tidak boleh kosong.", false);
                return;
            }

            DataKendaraanPelanggan.insertPelanggan(nama, cbMember.isSelected());
            refresh.run();

            tfNama.clear();
            cbMember.setSelected(false);
            setStatus(status, "Perintah Insert Pelanggan dijalankan untuk '" + nama + "'.", true);
        });

        HBox form = new HBox(15, tfNama, cbMember, btnTambah);
        form.setAlignment(Pos.CENTER_LEFT);

        // --- Tombol delete / refresh / menu ---
        Button btnHapus = new Button("Hapus Pelanggan Terpilih");
        Button btnRefresh = new Button("Refresh");
        Button btnMenu = new Button("Menu");

        btnHapus.setOnAction(e -> {
            Pelanggan selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(status, "Pilih pelanggan di tabel terlebih dahulu.", false);
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Hapus pelanggan '" + selected.getNama() + "'?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    DataKendaraanPelanggan.deletePelanggan(selected.getId());
                    refresh.run();
                    setStatus(status, "Perintah Delete pelanggan dijalankan untuk '" + selected.getNama() + "'.", true);
                }
            });
        });

        btnRefresh.setOnAction(e -> {
            refresh.run();
            setStatus(status, "Data pelanggan diperbarui.", true);
        });

        btnMenu.setOnAction(e -> {
            if(user.isAdmin()) menuAdmin(user);
            else menuPetugas(user);
        });

        HBox actions = new HBox(10, btnHapus, btnRefresh, btnMenu);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox bottom = new VBox(10, new Label("Insert pelanggan Baru:"), form, actions, status);
        bottom.setPadding(new Insets(10, 0, 0, 0));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 10, 0));
        root.setCenter(table);
        root.setBottom(bottom);

        stage.setScene(new Scene(root, 650, 480));

    }

    private void ShowTabelKendaraan(User user) {
        Label header = new Label("Tabel Kendaraan - " + user.getUsername());
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        // --- Tabel kendaraan ---
        TableView<Kendaraan> table = new TableView<>();

        TableColumn<Kendaraan, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        TableColumn<Kendaraan, String> colPemilikId = new TableColumn<>("Pemilik_id");
        colPemilikId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPemilikId()));

        final String belumAssigned = "Belum Assigned";
        TableColumn<Kendaraan, String> colMekanikId = new TableColumn<>("Mekanik_id");
        colMekanikId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMekanikId() == null ? belumAssigned : c.getValue().getMekanikId()));

        TableColumn<Kendaraan, String> colJenis = new TableColumn<>("Jenis");
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().jenis()));

        TableColumn<Kendaraan, String> colTahun = new TableColumn<>("Tahun");
        colTahun.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTahun()));

        TableColumn<Kendaraan, String> colModel = new TableColumn<>("Model");
        colModel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModel()));

        TableColumn<Kendaraan, String> colMerk = new TableColumn<>("Merk");
        colMerk.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMerk()));

        TableColumn<Kendaraan, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().toString()));

        TableColumn<Kendaraan, String> colCC = new TableColumn<>("CC");
        colCC.setCellValueFactory(c -> c.getValue() instanceof Bermesin k ?
            new SimpleStringProperty(String.valueOf(k.CCMesin())) : new SimpleStringProperty("-"));

        table.getColumns().addAll(colId, colPemilikId, colMekanikId, colJenis, colTahun, colModel, colMerk, colStatus, colCC);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable refresh = () -> {
            Main.staticKendaraanList = DataKendaraanPelanggan.getAllKendaraan();
            table.setItems(FXCollections.observableArrayList(Main.staticKendaraanList));
        };
        refresh.run();

        enum Opsi { INSERT_DELETE, ASSIGN, SELESAIKAN }
        ChoiceBox<Opsi> cbOpsi = new ChoiceBox<>();
        cbOpsi.getItems().addAll(Opsi.values());

        Label status = new Label();
        Button btnRefresh = new Button("Refresh");
        Button btnMenu = new Button("Menu");
        btnRefresh.setOnAction(e -> { refresh.run(); setStatus(status, "Data kendaraan diperbarui.", true); });
        btnMenu.setOnAction(e -> { if (user.isAdmin()) menuAdmin(user); else menuPetugas(user); });

        HBox menuRefresh = new HBox(10, btnMenu, btnRefresh);

        // panel yang isinya ganti"
        VBox panelArea = new VBox();

        VBox center = new VBox(10, table, new HBox(10, new Label("Opsi:"), cbOpsi));
        VBox.setVgrow(table, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(header);
        root.setCenter(center);
        root.setBottom(new VBox(10, panelArea, menuRefresh, status));

        cbOpsi.valueProperty().addListener((obs, lama, baru) -> {
            Node panel = switch (baru) {
                case INSERT_DELETE -> panelInsertDeleteKendaraan(table, status, refresh);
                case ASSIGN        -> panelAssignMekanikKendaraan(table, status, refresh);
                case SELESAIKAN    -> panelAssignMekanikKendaraan(table, status, refresh); //placeholder
            };
            panelArea.getChildren().setAll(panel);
        });
        cbOpsi.setValue(Opsi.INSERT_DELETE);

        stage.setScene(new Scene(root, 650, 480));

    }

    private Node panelInsertDeleteKendaraan(TableView<Kendaraan> table, Label status, Runnable refresh) {
        // --------Form insert kendaraan----------
        ChoiceBox<Pelanggan> cbPemilik = new ChoiceBox<>();
        cbPemilik.getItems().setAll(Main.staticPelangganList);
        cbPemilik.setConverter(new StringConverter<>() {
            @Override public String toString(Pelanggan p) { return p == null ? "" : p.getNama() + " (" + p.getId() + ")"; }
            @Override public Pelanggan fromString(String s) { return null; }
        });

        ComboBox<Mekanik> cbMekanik = new ComboBox<>();
        cbMekanik.getItems().setAll(Main.staticMekanikList);
        cbMekanik.setConverter(new StringConverter<>() {
            @Override public String toString(Mekanik m) { return m == null ? "" : m.getNama() + " (" + m.getId() + ")"; }
            @Override public Mekanik fromString(String s) { return null; }
        });
        cbMekanik.setPromptText("Belum Assigned");

        ChoiceBox<String> cbJenis = new ChoiceBox<>();
        cbJenis.getItems().addAll(JenisKendaraan.Mobil, JenisKendaraan.Motor, JenisKendaraan.Sepeda);
        cbJenis.setValue(null);

        TextField tfTahun = new TextField();
        tfTahun.setPromptText("Tahun");
        TextField tfModel = new TextField();
        tfModel.setPromptText("Model");
        TextField tfMerk = new TextField();
        tfMerk.setPromptText("Merk");
        TextField tfCC = new TextField();
        tfCC.setPromptText("CC");

        Runnable clearForm = () -> {
            cbJenis.setValue(null);
            cbPemilik.setValue(null);
            cbMekanik.setValue(null);
            tfTahun.clear();
            tfModel.clear();
            tfMerk.clear();
            tfCC.clear();
        };

        Button btnTambah = new Button("Tambah Kendaraan");

        btnTambah.setOnAction(e -> {
            Pelanggan pemilik = cbPemilik.getValue();
            Mekanik mekanik = cbMekanik.getValue();
            String jenis = cbJenis.getValue();

            if (pemilik == null || jenis == null || jenis.isBlank()) {
                setStatus(status, "Pastikan pemilik dan jenis sudah terpilih.", false);
                return;
            }

            String tahun = tfTahun.getText().trim();
            String model = tfModel.getText().trim();
            String merk = tfMerk.getText().trim();
            String cc = tfCC.getText();

            int thn;
            try {
                thn = Integer.parseInt(tahun);
                if (thn < 1900 || thn > Year.now().getValue() + 1) throw new NumberFormatException(); // gamungkinlah sebelum 1900
            } catch (NumberFormatException ex) {
                setStatus(status, "Tahun tidak valid.", false);
                return;
            }

            int ccMesin;
            try {
                ccMesin = Integer.parseInt(cc);
            }catch (NumberFormatException ex) {
                setStatus(status, "CC tidak valid.", false);
                return;
            }

            if (model.isEmpty() || merk.isEmpty()) {
                setStatus(status, "Model dan Merk tidak boleh kosong.", false);
                return;
            }

            if(JenisKendaraan.Bermesin(jenis)) {

            }

            String mekanikId = (mekanik == null) ? null : mekanik.getId();
            StatusKendaraan st = (mekanikId == null) ? StatusKendaraan.Standby : StatusKendaraan.Diservis;
            boolean ok = DataKendaraanPelanggan.insertKendaraan(pemilik.getId(), mekanikId, jenis, String.valueOf(thn), model, merk, st, ccMesin);
            if (ok) {
                if(!(mekanikId == null) && !(mekanik.getStatus() == StatusMekanik.Assigned)) {
                    DataKaryawan.updateStatusMekanik(mekanik, StatusMekanik.Assigned); // sebenernya gaperlu if statement tapi buat jaga"
                }
                refresh.run();
                clearForm.run();
            }
            setStatus(status, ok ? "Kendaraan ditambahkan." : "Gagal menambahkan kendaraan.", ok);
        });

        // ------Tombol clear------------
        Button btnClearForm = new Button("Clear");
        btnClearForm.setOnAction(e -> {
            clearForm.run();
        });

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(7);
        grid.addRow(0, new Label("Jenis:"),   cbJenis,   new Label("Tahun:"), tfTahun);
        grid.addRow(1, new Label("Pemilik:"), cbPemilik, new Label("Model:"), tfModel);
        grid.addRow(2, new Label("Mekanik:"), cbMekanik, new Label("Merk:"),  tfMerk);
        VBox tombolAddClear = new VBox(7, btnTambah, btnClearForm);
        HBox form = new HBox(15, grid, tombolAddClear);
        form.setAlignment(Pos.CENTER_LEFT);

        // ------Tombol delete------------
        Button btnHapus = new Button("Hapus Kendaraan Terpilih");

        btnHapus.setOnAction(e -> {
            Kendaraan selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(status, "Pilih kendaraan di tabel terlebih dahulu.", false);
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus kendaraan '" + selected.getId() + "(" + selected.getModel() + ")'?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    boolean ok = DataKendaraanPelanggan.deleteKendaraan(selected.getId());
                    if (ok) refresh.run();
                    setStatus(status, ok ? "Kendaraan dihapus" : "Gagal menghapus kendaraan", ok);
                }
            });
        });

        return new VBox(10, new Label("Insert kendaraan Baru:"), form, btnHapus, status);
    }

    private Node panelAssignMekanikKendaraan(TableView<Kendaraan> table, Label status, Runnable refresh) {
        ChoiceBox<Mekanik> cbMekanik = new ChoiceBox<>();
        cbMekanik.getItems().setAll(Main.staticMekanikList);
        cbMekanik.setConverter(new StringConverter<>() {
            @Override public String toString(Mekanik m) { return m == null ? "" : m.getNama() + " (" + m.getId() + ")"; }
            @Override public Mekanik fromString(String s) { return null; }
        });

        Button btnAssign = new Button("Assign mekanik");
        btnAssign.setOnAction(e -> {
            Mekanik m = cbMekanik.getValue();
            Kendaraan k = table.getSelectionModel().getSelectedItem();
            if (m == null)  { setStatus(status, "Pilih mekanik terlebih dahulu.", false); return; }
            if (k == null)  { setStatus(status, "Pilih kendaraan di tabel terlebih dahulu.", false); return; }
            if (k.getStatus() == StatusKendaraan.Selesai) { setStatus(status, "Kendaraan sudah selesai diservis.", false); return; }
            if (m.getStatus() == StatusMekanik.Assigned) { setStatus(status, "Mekanik sedang sibuk.", false); return; }

            boolean ok = DataTransaksi.assignMekanik(k, m);
            if (ok) refresh.run();
            setStatus(status, ok ? "Mekanik berhasil di-assign." : "Gagal assign mekanik.", ok);
        });

        return new VBox(10, new Label("Assign mekanik pada kendaraan terpilih:"), cbMekanik, btnAssign, status);
    }

    private Node panelSelesaiServis(TableView<Kendaraan> table, Label status, Runnable refresh) {
        ChoiceBox<Mekanik> cbMekanik = new ChoiceBox<>();
        cbMekanik.getItems().setAll(Main.staticMekanikList);
        cbMekanik.setConverter(new StringConverter<>() {
            @Override public String toString(Mekanik m) { return m == null ? "" : m.getNama() + " (" + m.getId() + ")"; }
            @Override public Mekanik fromString(String s) { return null; }
        });

        Button btnAssign = new Button("Assign mekanik");
        btnAssign.setOnAction(e -> {
            Mekanik m = cbMekanik.getValue();
            Kendaraan k = table.getSelectionModel().getSelectedItem();
            if (m == null)  { setStatus(status, "Pilih mekanik terlebih dahulu.", false); return; }
            if (k == null)  { setStatus(status, "Pilih kendaraan di tabel terlebih dahulu.", false); return; }
            if (k.getStatus() == StatusKendaraan.Selesai) { setStatus(status, "Kendaraan sudah selesai diservis.", false); return; }
            if (m.getStatus() == StatusMekanik.Assigned) { setStatus(status, "Mekanik sedang sibuk.", false); return; }

            boolean ok = DataTransaksi.assignMekanik(k, m);
            if (ok) refresh.run();
            setStatus(status, ok ? "Mekanik berhasil di-assign." : "Gagal assign mekanik.", ok);
        });

        return new VBox(10, new Label("Assign mekanik pada kendaraan terpilih:"), cbMekanik, btnAssign, status);
    }



}