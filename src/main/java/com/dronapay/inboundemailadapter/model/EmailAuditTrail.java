package com.dronapay.inboundemailadapter.model;

import java.util.Date;
import java.util.List;

import org.hibernate.annotations.Type;
import org.springframework.format.annotation.DateTimeFormat;

import io.hypersistence.utils.hibernate.type.array.StringArrayType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;

@Entity
@Table(name = "emailaudittrail", schema = "ui")
@Data
public class EmailAuditTrail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auditid", nullable = false)
    private Integer auditId;

    // @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.MERGE)
    // @JoinColumn(name = "emailtemplateid")
    // private EmailModel emailTemplateId;

    @Column(name = "sentsubject", columnDefinition = "TEXT")
    private String sentSubject;

    @Column(name = "sentbody", columnDefinition = "TEXT")
    private String sendBody;

    @Column(name = "correlation_id")
    private String correlationId;

    @Temporal(TemporalType.TIMESTAMP)
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @Column(name = "senttimestamp")
    private Date sentTimeStamp;

    @Column(name = "responsesubject", columnDefinition = "TEXT")
    private String responseSubject;

    @Column(name = "responsebody", columnDefinition = "TEXT")
    private String responseBody;

    @Type(StringArrayType.class)
    @Column(name = "responseattachments", columnDefinition = "TEXT[]")
    private String[] responseAttachments;

    @Temporal(TemporalType.TIMESTAMP)
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @Column(name = "responsetimestamp")
    private Date responseTimeStamp;

    @Temporal(TemporalType.TIMESTAMP)
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @Column(name = "statustimestamp")
    private Date statusTimeStamp;

    @Column(name = "processingstatus")
    private Integer processingStatus;

}
