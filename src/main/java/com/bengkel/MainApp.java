package com.bengkel;

import com.bengkel.Class.Karyawan.Mekanik;
import com.bengkel.Class.Karyawan.User;
import com.bengkel.Class.KendaraanPelanggan.JenisKendaraan;
import com.bengkel.Class.KendaraanPelanggan.Kendaraan;
import com.bengkel.Class.KendaraanPelanggan.Pelanggan;
import com.bengkel.Enums.StatusMekanik;
import com.bengkel.MasterData.DataKaryawan;
import com.bengkel.MasterData.DataKendaraanPelanggan;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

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
        tfLogin.setPromptText("ID atau Nama User");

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
                status.setText("ID/Nama dan Password harus diisi.");
                return;
            }

            User user = Main.login(input, pass);
            if (user == null) {
                status.setText("ID/Nama atau Password salah.");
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
        btnTabelMekanik.setOnAction(e -> showMekanikTable(user));
        btnTabelPelanggan.setOnAction(e -> showPelangganTable(user));
        btnTabelKendaraan.setOnAction(e -> showKendaraanTable(user));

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

        btnTabelUsers.setOnAction(e -> adminShowUsers(admin));
        btnTabelMekanik.setOnAction(e -> showMekanikTable(admin));
        btnTabelPelanggan.setOnAction(e -> showPelangganTable(admin));
        btnTabelKendaraan.setOnAction(e -> showKendaraanTable(admin));
        btnLogout.setOnAction(e -> showLogin());

        VBox actions = new VBox(10, header, btnTabelUsers, btnTabelMekanik, btnTabelPelanggan, btnTabelKendaraan, btnLogout, status);
        actions.setPadding(new Insets(10, 0, 0, 0));
        actions.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(actions, 400, 280));
    }

    private void adminShowUsers(User admin) {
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

    private void showMekanikTable(User user) {
        Label header = new Label("Tabel Mekanik - " + user.getUsername());
        header.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        // --- Tabel mekanik ---
        TableView<Mekanik> table = new TableView<>();

        TableColumn<Mekanik, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        TableColumn<Mekanik, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));

        TableColumn<Mekanik, String> colKendaraanId = new TableColumn<>("Kendaraan_Id");
        colKendaraanId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAssignedKendaraanId()));

        TableColumn<Mekanik, String> colStatus= new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().toString()));

        table.getColumns().addAll(colId, colNama, colKendaraanId, colStatus);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable refresh = () -> {
            Main.staticMekanikList = DataKaryawan.getAllMekanik();
            table.setItems(FXCollections.observableArrayList(Main.staticMekanikList));
        };
        refresh.run();

        // --- Form insert mekanik ---
        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama mekanik");
        TextField tfKendaraan = new TextField();
        tfKendaraan.setPromptText("Kendaraan_Id");
        Button btnTambah = new Button("Tambah Mekanik");

        String standby = StatusMekanik.Standby.toString();
        String istirahat = StatusMekanik.Istirahat.toString();
        String assigned =StatusMekanik.Assigned.toString();

        ChoiceBox<String> choiceBoxStatus = new ChoiceBox<>();
        choiceBoxStatus.getItems().addAll(standby, istirahat, assigned);
        choiceBoxStatus.setValue(standby);

        Label status = new Label();

        btnTambah.setOnAction(e -> {
            String nama = tfNama.getText().trim();
            String kendaraan = tfKendaraan.getText().trim();

            if (nama.isEmpty() || kendaraan.isEmpty()) {
                setStatus(status, "Nama dan kendaraan_id tidak boleh kosong.", false);
                return;
            }

            DataKaryawan.insertMekanik(nama, kendaraan, StatusMekanik.valueOf(choiceBoxStatus.getValue()));

            tfNama.clear();
            tfKendaraan.clear();
            choiceBoxStatus.setValue(standby);
            setStatus(status, "Perintah Insert Mekanik dijalankan untuk '" + nama + "'.", true);
        });

        HBox form = new HBox(10, tfNama, tfKendaraan, choiceBoxStatus, btnTambah);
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

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Hapus mekanik '" + selected.getNama() + "'?", ButtonType.YES, ButtonType.NO);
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

        if(user.isAdmin())
            btnMenu.setOnAction(e -> menuAdmin(user));
        else
            btnMenu.setOnAction(e -> menuPetugas(user));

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

    private void showPelangganTable(User user) {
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

        if(user.isAdmin())
            btnMenu.setOnAction(e -> menuAdmin(user));
        else
            btnMenu.setOnAction(e -> menuPetugas(user));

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

    private void showKendaraanTable(User user) {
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

        table.getColumns().addAll(colId, colPemilikId, colMekanikId, colJenis, colTahun, colModel, colMerk);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable refresh = () -> {
            Main.staticKendaraanList = DataKendaraanPelanggan.getAllKendaraan();
            table.setItems(FXCollections.observableArrayList(Main.staticKendaraanList));
        };
        refresh.run();

        // --- Form insert kendaraan ---
        ChoiceBox<String> choiceBoxPemilik = new ChoiceBox<>();
        for (Pelanggan pelanggan: Main.staticPelangganList) {
            choiceBoxPemilik.getItems().add(pelanggan.getNama() + "(" + pelanggan.getId() + ")");
        }
        choiceBoxPemilik.setValue(null);

        ChoiceBox<String> choiceBoxMekanik = new ChoiceBox<>();
        choiceBoxMekanik.getItems().add(belumAssigned);
        for (Mekanik mekanik: Main.staticMekanikList) {
            choiceBoxMekanik.getItems().add(mekanik.getNama() + "(" + mekanik.getId() + ")");
        }
        choiceBoxMekanik.setValue(null);

        ChoiceBox<String> choiceBoxJenis = new ChoiceBox<>();
        choiceBoxJenis.getItems().addAll(JenisKendaraan.Mobil, JenisKendaraan.Motor); //Update kalau sudah add kendaraan ketiga
        choiceBoxJenis.setValue(null);

        TextField tfTahun = new TextField();
        tfTahun.setPromptText("Tahun");
        TextField tfModel = new TextField();
        tfModel.setPromptText("Model");
        TextField tfMerk = new TextField();
        tfMerk.setPromptText("Merk");

        Button btnTambah = new Button("Tambah Kendaraan");

        Label status = new Label();

        btnTambah.setOnAction(e -> {
            String pemilik = choiceBoxPemilik.getValue();
            String mekanik = choiceBoxMekanik.getValue();
            String jenis = choiceBoxJenis.getValue();

            if (pemilik == null || pemilik.isBlank() || jenis == null || jenis.isBlank()) {
                setStatus(status, "Pastikan pemilik dan jenis sudah terpilih.", false);
                return;
            }
            pemilik = pemilik.trim();
            jenis = jenis.trim();

            int pemilikIdStartIndex = 0;
            for (char a : pemilik.toCharArray()) {
                pemilikIdStartIndex++;
                if (String.valueOf(a).equals("("))
                    break;
            }
            String pemilikId = pemilik.substring(pemilikIdStartIndex, pemilikIdStartIndex + 8);

            String mekanikId;
            if(mekanik == null)
                mekanikId = null;
            else if (!mekanik.isEmpty() && !mekanik.equals(belumAssigned)) {
                int mekanikIdStartIndex = 0;
                for (char a : mekanik.toCharArray()) {
                    mekanikIdStartIndex++;
                    if (String.valueOf(a).equals("("))
                        break;
                }
                mekanikId = mekanik.substring(mekanikIdStartIndex, mekanikIdStartIndex + 8);
            }
            else
                mekanikId = null;

            String tahun = tfTahun.getText().trim();
            String model = tfModel.getText().trim();
            String merk = tfMerk.getText().trim();

            if (model.isEmpty() || merk.isEmpty()) {
                setStatus(status, "Model dan Merk tidak boleh kosong.", false);
                return;
            }

            DataKendaraanPelanggan.insertKendaraan(pemilikId, mekanikId, jenis, tahun, model, merk);
            refresh.run();

            tfTahun.clear();
            tfModel.clear();
            tfMerk.clear();
            setStatus(status, "Perintah Insert kendaraan dijalankan untuk " + model + " " + tahun, true);
        });

        VBox choiceBoxesLabels = new VBox(7, new Label("Jenis: "), new Label("Pemilik: "), new Label("Mekanik: "));
        VBox choiceBoxes = new VBox(7, choiceBoxJenis, choiceBoxPemilik, choiceBoxMekanik);
        VBox textFields = new VBox(7, tfTahun, tfModel, tfMerk);
        HBox form = new HBox(15, choiceBoxesLabels, choiceBoxes, textFields, btnTambah);
        form.setAlignment(Pos.CENTER_LEFT);

        // --- Tombol delete / refresh / menu ---
        Button btnHapus = new Button("Hapus Kendaraan Terpilih");
        Button btnRefresh = new Button("Refresh");
        Button btnMenu = new Button("Menu");

        btnHapus.setOnAction(e -> {
            Kendaraan selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus(status, "Pilih kendaraan di tabel terlebih dahulu.", false);
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Hapus kendaraan '" + selected.getId() + "(" + selected.getModel() + ")'?", ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    DataKendaraanPelanggan.deleteKendaraan(selected.getId());
                    refresh.run();
                    setStatus(status, "Perintah Delete kendaraan dijalankan untuk '" + selected.getId() + "(" + selected.getModel() + ")'.", true);
                }
            });
        });

        btnRefresh.setOnAction(e -> {
            refresh.run();
            setStatus(status, "Data kendaraan diperbarui.", true);
        });

        if(user.isAdmin())
            btnMenu.setOnAction(e -> menuAdmin(user));
        else
            btnMenu.setOnAction(e -> menuPetugas(user));

        HBox actions = new HBox(10, btnHapus, btnRefresh, btnMenu);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox bottom = new VBox(10, new Label("Insert kendaraan Baru:"), form, actions, status);
        bottom.setPadding(new Insets(10, 0, 0, 0));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 10, 0));
        root.setCenter(table);
        root.setBottom(bottom);

        stage.setScene(new Scene(root, 650, 480));

    }


}