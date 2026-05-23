package com.antivirus.lab.dto;

import com.antivirus.lab.model.MalwareSignature;
import com.antivirus.lab.model.SignatureStatus;

/** подпись и проверка
 * Полезная нагрузка для ЭЦП: только поля, участвующие в подписи (без updatedAt и digitalSignatureBase64).
 */
public class SignatureSigningPayload {

    private String threatName;
    private String firstBytesHex;
    private String remainderHashHex;
    private long remainderLength;
    private String fileType;
    private long offsetStart;
    private long offsetEnd;
    private SignatureStatus status;

    public static SignatureSigningPayload from(MalwareSignature signature) {
        SignatureSigningPayload payload = new SignatureSigningPayload();
        payload.setThreatName(signature.getThreatName());
        payload.setFirstBytesHex(signature.getFirstBytesHex());
        payload.setRemainderHashHex(signature.getRemainderHashHex());
        payload.setRemainderLength(signature.getRemainderLength());
        payload.setFileType(signature.getFileType());
        payload.setOffsetStart(signature.getOffsetStart());
        payload.setOffsetEnd(signature.getOffsetEnd());
        payload.setStatus(signature.getStatus());
        return payload;
    }

    public String getThreatName() {
        return threatName;
    }

    public void setThreatName(String threatName) {
        this.threatName = threatName;
    }

    public String getFirstBytesHex() {
        return firstBytesHex;
    }

    public void setFirstBytesHex(String firstBytesHex) {
        this.firstBytesHex = firstBytesHex;
    }

    public String getRemainderHashHex() {
        return remainderHashHex;
    }

    public void setRemainderHashHex(String remainderHashHex) {
        this.remainderHashHex = remainderHashHex;
    }

    public long getRemainderLength() {
        return remainderLength;
    }

    public void setRemainderLength(long remainderLength) {
        this.remainderLength = remainderLength;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public long getOffsetStart() {
        return offsetStart;
    }

    public void setOffsetStart(long offsetStart) {
        this.offsetStart = offsetStart;
    }

    public long getOffsetEnd() {
        return offsetEnd;
    }

    public void setOffsetEnd(long offsetEnd) {
        this.offsetEnd = offsetEnd;
    }

    public SignatureStatus getStatus() {
        return status;
    }

    public void setStatus(SignatureStatus status) {
        this.status = status;
    }
}
