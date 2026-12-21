
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener {

    private final int LEBAR = 600;
    private final int TINGGI = 500;
    private final int UKURAN = 20;

    private final int KOLOM = LEBAR / UKURAN;
    private final int BARIS = TINGGI / UKURAN;

    private final int[] x = new int[KOLOM * BARIS + 1];
    private final int[] y = new int[KOLOM * BARIS + 1];

    private int panjang = 5;
    private int skor = 0;

    // Arah: 0 = atas, 1 = kanan, 2 = bawah, 3 = kiri
    private int arah = 1;

    private int makananX;
    private int makananY;

    private boolean gameOver = false;

    private final Random random = new Random();
    private Timer timer;

    public SnakeGame() {

        setPreferredSize(new Dimension(LEBAR, TINGGI));
        setBackground(Color.BLACK);
        setFocusable(true);

        mulaiGame();
        aturTombol();

        timer = new Timer(120, this);
        timer.start();
    }

    private void mulaiGame() {

        panjang = 5;
        skor = 0;
        arah = 1;
        gameOver = false;

        int tengahX = KOLOM / 2;
        int tengahY = BARIS / 2;

        for (int i = 0; i < panjang; i++) {
            x[i] = tengahX - i;
            y[i] = tengahY;
        }

        buatMakanan();
    }

    private void aturTombol() {

        tombol("UP", KeyEvent.VK_UP, () -> ubahArah(0));
        tombol("DOWN", KeyEvent.VK_DOWN, () -> ubahArah(2));
        tombol("LEFT", KeyEvent.VK_LEFT, () -> ubahArah(3));
        tombol("RIGHT", KeyEvent.VK_RIGHT, () -> ubahArah(1));

        tombol("W", KeyEvent.VK_W, () -> ubahArah(0));
        tombol("S", KeyEvent.VK_S, () -> ubahArah(2));
        tombol("A", KeyEvent.VK_A, () -> ubahArah(3));
        tombol("D", KeyEvent.VK_D, () -> ubahArah(1));

        tombol("ENTER", KeyEvent.VK_ENTER, () -> {
            if (gameOver) {
                mulaiGame();
                timer.start();
                repaint();
            }
        });
    }

    private void tombol(String nama, int kode, Runnable aksi) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(kode, 0), nama);

        getActionMap().put(nama, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aksi.run();
            }
        });
    }

    private void ubahArah(int arahBaru) {

        if (gameOver) {
            return;
        }

        if ((arah + 2) % 4 != arahBaru) {
            arah = arahBaru;
        }
    }

    private void buatMakanan() {

        boolean samaDenganUlar;

        do {
            makananX = random.nextInt(KOLOM);
            makananY = random.nextInt(BARIS);

            samaDenganUlar = false;

            for (int i = 0; i < panjang; i++) {
                if (x[i] == makananX && y[i] == makananY) {
                    samaDenganUlar = true;
                    break;
                }
            }

        } while (samaDenganUlar);
    }

    private void gerakkanUlar() {

        for (int i = panjang; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (arah) {
            case 0:
                y[0]--;
                break;

            case 1:
                x[0]++;
                break;

            case 2:
                y[0]++;
                break;

            case 3:
                x[0]--;
                break;
                
        }
        // Jika ular keluar dari batas layar
if (x[0] >= KOLOM) {
    x[0] = 0;
}

if (x[0] < 0) {
    x[0] = KOLOM - 1;
}

if (y[0] >= BARIS) {
    y[0] = 0;
}

if (y[0] < 0) {
    y[0] = BARIS - 1;
}

        // Memeriksa apakah ular memakan makanan
        if (x[0] == makananX && y[0] == makananY) {
            panjang++;
            skor += 10;
            buatMakanan();
        }

        cekTabrakan();
    }

    private void cekTabrakan() {

    // Memeriksa tabrakan dengan tubuh sendiri
    for (int i = 1; i < panjang; i++) {

        if (x[0] == x[i] && y[0] == y[i]) {
            gameOver = true;
            break;
        }
    }

    if (gameOver) {
        timer.stop();
    }
}
    @Override
    public void actionPerformed(ActionEvent e) {

        if (!gameOver) {
            gerakkanUlar();
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // Menampilkan skor
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.drawString("SKOR: " + skor, 15, 25);

        // Menggambar makanan
        g2.setColor(Color.RED);
        g2.fillOval(
                makananX * UKURAN,
                makananY * UKURAN,
                UKURAN,
                UKURAN
        );

        // Menggambar ular
        for (int i = 0; i < panjang; i++) {

            if (i == 0) {
                g2.setColor(Color.GREEN);
            } else {
                g2.setColor(new Color(0, 150, 0));
            }

            g2.fillRoundRect(
                    x[i] * UKURAN,
                    y[i] * UKURAN,
                    UKURAN - 2,
                    UKURAN - 2,
                    8,
                    8
            );
        }

        // Tampilan ketika game berakhir
        if (gameOver) {

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 40));

            String pesan = "GAME OVER";
            FontMetrics fm = g2.getFontMetrics();

            int posisiX = (LEBAR - fm.stringWidth(pesan)) / 2;

            g2.drawString(pesan, posisiX, TINGGI / 2);

            g2.setFont(new Font("Arial", Font.PLAIN, 20));

            String ulang = "Tekan ENTER untuk bermain lagi";
            FontMetrics fm2 = g2.getFontMetrics();

            int posisiUlang =
                    (LEBAR - fm2.stringWidth(ulang)) / 2;

            g2.drawString(ulang, posisiUlang, TINGGI / 2 + 40);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Game Ular Sederhana");

            SnakeGame game = new SnakeGame();

            frame.add(game);
            frame.pack();

            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setVisible(true);
        });
    }
}
