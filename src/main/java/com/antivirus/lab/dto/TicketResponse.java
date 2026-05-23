package com.antivirus.lab.dto;

/**
 * Ответ с тикетом и электронной цифровой подписью (ЭЦП).
 */
public class TicketResponse {

    private Ticket ticket;

    /** ЭЦП тикета (Base64, SHA256withRSA) */
    private String signature;

    /** Алгоритм подписи */
    private String signatureAlgorithm;

    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }

    public String getSignatureAlgorithm() { return signatureAlgorithm; }
    public void setSignatureAlgorithm(String signatureAlgorithm) {
        this.signatureAlgorithm = signatureAlgorithm;
    }
}
