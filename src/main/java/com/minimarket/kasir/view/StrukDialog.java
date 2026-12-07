package com.minimarket.kasir.view;

import com.minimarket.kasir.model.DetailPenjualan;
import com.minimarket.kasir.model.Penjualan;
import com.minimarket.kasir.util.RupiahUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.print.PrinterException;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class StrukDialog extends JDialog {
    private final JEditorPane editor = new JEditorPane("text/html", "");

    public StrukDialog(java.awt.Frame owner, Penjualan sale) {
        super(owner, Ui.title("Struk " + sale.getNoFaktur()), true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        editor.setEditable(false);
        editor.setContentType("text/html");
        editor.setBackground(Ui.SURFACE);
        editor.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        editor.setText(receiptHtml(sale));
        editor.setCaretPosition(0);
        editor.setPreferredSize(new Dimension(330, 480));
        JButton print = Ui.primaryButton("Cetak struk");
        print.addActionListener(event -> printReceipt());
        JPanel buttons = Ui.cardPanel(new BorderLayout());
        buttons.add(print, BorderLayout.EAST);
        add(new JScrollPane(editor), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(380, 600);
        setLocationRelativeTo(owner);
    }

    private String receiptHtml(Penjualan sale) {
        StringBuilder html = new StringBuilder("<html><body style='font-family:monospace;width:290px'>")
                .append("<center><b>MINIMARKET 25210098 - SULMAWATI KATILI</b><br>")
                .append("================================<br>")
                .append(escape(sale.getNoFaktur())).append("<br>")
                .append(sale.getTanggal().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")))
                .append("<br>Kasir: ").append(escape(sale.getNamaKasir()))
                .append("</center><hr>");
        for (DetailPenjualan item : sale.getDetail()) {
            html.append(escape(item.getNamaBarang())).append("<br>")
                    .append(item.getQty()).append(" x ").append(RupiahUtil.format(item.getHarga()))
                    .append("<span style='float:right'>").append(RupiahUtil.format(item.getSubtotal()))
                    .append("</span><br>");
        }
        return html.append("<hr>Total: ").append(RupiahUtil.format(sale.getTotal()))
                .append("<br>Diskon: ").append(RupiahUtil.format(sale.getDiskon()))
                .append("<br><b>Tagihan: ").append(RupiahUtil.format(sale.getTotal() - sale.getDiskon()))
                .append("</b><br>Bayar: ").append(RupiahUtil.format(sale.getBayar()))
                .append("<br>Kembalian: ").append(RupiahUtil.format(sale.getKembalian()))
                .append("<hr><center>Terima kasih</center></body></html>").toString();
    }

    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private void printReceipt() {
        try { editor.print(); }
        catch (PrinterException exception) { Ui.error(this, exception); }
    }
}
