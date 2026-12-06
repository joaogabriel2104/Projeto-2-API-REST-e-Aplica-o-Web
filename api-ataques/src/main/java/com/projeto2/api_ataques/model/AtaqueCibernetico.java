package com.projeto2.api_ataques.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "ataques_ciberneticos")
public class AtaqueCibernetico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "event_timestamp")
    private LocalDateTime timestamp;
    @Column(name = "source_ip_address")
    private String sourceIpAddress;
    @Column(name = "destination_ip_address")
    private String destinationIpAddress;
    @Column(name = "source_port")
    private Integer sourcePort;
    @Column(name = "destination_port")
    private Integer destinationPort;
    private String protocol;
    @Column(name = "packet_length")
    private Integer packetLength;
    @Column(name = "packet_type")
    private String packetType;
    @Column(name = "traffic_type")
    private String trafficType;
    @Column(name = "payload_data", columnDefinition = "TEXT")
    private String payloadData;
    @Column(name = "malware_indicators")
    private String malwareIndicators;
    @Column(name = "anomaly_scores")
    private Double anomalyScores;
    @Column(name = "alerts_warnings")
    private String alertsWarnings;
    @Column(name = "attack_type")
    private String attackType;
    @Column(name = "attack_signature")
    private String attackSignature;
    @Column(name = "action_taken")
    private String actionTaken;
    @Column(name = "severity_level")
    private String severityLevel;
    @Column(name = "user_information", columnDefinition = "TEXT")
    private String userInformation;
    @Column(name = "device_information", columnDefinition = "TEXT")
    private String deviceInformation;
    @Column(name = "network_segment")
    private String networkSegment;
    @Column(name = "geo_location_data", columnDefinition = "TEXT")
    private String geoLocationData;
    @Column(name = "proxy_information")
    private String proxyInformation;
    @Column(name = "firewall_logs", columnDefinition = "TEXT")
    private String firewallLogs;
    @Column(name = "ids_ips_alerts")
    private String idsIpsAlerts;
    @Column(name = "log_source")
    private String logSource;

    public Long getId() { return id; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getSourceIpAddress() { return sourceIpAddress; }
    public String getDestinationIpAddress() { return destinationIpAddress; }
    public Integer getSourcePort() { return sourcePort; }
    public Integer getDestinationPort() { return destinationPort; }
    public String getProtocol() { return protocol; }
    public Integer getPacketLength() { return packetLength; }
    public String getPacketType() { return packetType; }
    public String getTrafficType() { return trafficType; }
    public String getPayloadData() { return payloadData; }
    public String getMalwareIndicators() { return malwareIndicators; }
    public Double getAnomalyScores() { return anomalyScores; }
    public String getAlertsWarnings() { return alertsWarnings; }
    public String getAttackType() { return attackType; }
    public String getAttackSignature() { return attackSignature; }
    public String getActionTaken() { return actionTaken; }
    public String getSeverityLevel() { return severityLevel; }
    public String getUserInformation() { return userInformation; }
    public String getDeviceInformation() { return deviceInformation; }
    public String getNetworkSegment() { return networkSegment; }
    public String getGeoLocationData() { return geoLocationData; }
    public String getProxyInformation() { return proxyInformation; }
    public String getFirewallLogs() { return firewallLogs; }
    public String getIdsIpsAlerts() { return idsIpsAlerts; }
    public String getLogSource() { return logSource; }
}
