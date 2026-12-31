package com.carerelay.service;

import com.carerelay.model.Handoff;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/** Prints one SBAR handoff as a PDF page. */
@Service
public class HandoffPdfService {

    private final LedgerService ledger;

    public HandoffPdfService(LedgerService ledger) {
        this.ledger = ledger;
    }

    private static final Color TEAL = new Color(15, 118, 110);
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public byte[] pdf(Handoff h) {
        try {
            return build(h);
        } catch (Exception e) {
            throw new IllegalStateException("Could not create the handoff PDF", e);
        }
    }

    private byte[] build(Handoff h) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 48, 48, 48, 48);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, TEAL);
        Font head = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.DARK_GRAY);
        Font body = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
        Font small = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);

        doc.add(new Paragraph("CareRelay - Shift Handoff", title));
        doc.add(new Paragraph(PatientService.WARD_NAME + "  |  " + h.getShift().getLabel() + " shift, " + h.getShiftDate(), small));
        doc.add(new Paragraph(" "));

        var p = h.getPatient();
        doc.add(new Paragraph(p.getName() + "  (" + p.getAge() + " " + p.getGender() + ", Bed " + p.getBedNo() + ", UHID " + p.getUhid() + ")", head));
        doc.add(new Paragraph("Allergies: " + (p.hasAllergy() ? p.getAllergies() : "none known"), body));
        doc.add(new Paragraph(" "));

        PdfPTable t = new PdfPTable(new float[]{1.9f, 5f});
        t.setWidthPercentage(100);
        row(t, "S  Situation", h.getSituation(), head, body);
        row(t, "B  Background", h.getBackground(), head, body);
        row(t, "A  Assessment", h.getAssessment(), head, body);
        row(t, "R  Recommendation", h.getRecommendation(), head, body);
        if (h.getSummary() != null) row(t, "Summary", h.getSummary(), head, body);
        if (!h.getPendingList().isEmpty()) row(t, "Pending", String.join("\n", h.getPendingList()), head, body);
        doc.add(t);

        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Handed over by: " + h.getFromNurse().getFullName()
                + (h.getSubmittedAt() != null ? " at " + h.getSubmittedAt().format(F) : " (not submitted)"), body));
        doc.add(new Paragraph("Received by: " + (h.getToNurse() == null ? "-" : h.getToNurse().getFullName())
                + (h.getAcknowledgedAt() != null ? ", acknowledged at " + h.getAcknowledgedAt().format(F) : ", not acknowledged yet"), body));

        // CareChain proof: anyone holding this page can later check the handoff was not changed
        LedgerService.SealCheck seal = ledger.check(h);
        doc.add(new Paragraph(" "));
        if (seal.isUnsealed()) {
            doc.add(new Paragraph("CareChain: not sealed yet (the handoff has not been submitted).", small));
        } else {
            doc.add(new Paragraph("CareChain: block #" + seal.block() + ", fingerprint " + LedgerService.handoffFingerprint(h)
                    + (seal.isUnchanged() ? " - unchanged since it was sealed." : " - CHANGED after it was sealed. Check with the outgoing nurse."), small));
        }
        doc.close();
        return out.toByteArray();
    }

    private void row(PdfPTable t, String label, String text, Font head, Font body) {
        PdfPCell a = new PdfPCell(new Phrase(label, head));
        a.setPadding(8);
        a.setBackgroundColor(new Color(230, 244, 241));
        PdfPCell b = new PdfPCell(new Phrase(text == null ? "" : text, body));
        b.setPadding(8);
        t.addCell(a);
        t.addCell(b);
    }
}
