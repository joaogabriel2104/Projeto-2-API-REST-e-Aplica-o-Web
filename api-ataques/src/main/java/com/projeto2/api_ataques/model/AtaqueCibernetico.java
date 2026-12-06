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

    public AtaqueCibernetico() {
    }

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

    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setSourceIpAddress(String sourceIpAddress) { this.sourceIpAddress = sourceIpAddress; }
    public void setDestinationIpAddress(String destinationIpAddress) { this.destinationIpAddress = destinationIpAddress; }
    public void setSourcePort(Integer sourcePort) { this.sourcePort = sourcePort; }
    public void setDestinationPort(Integer destinationPort) { this.destinationPort = destinationPort; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
    public void setPacketLength(Integer packetLength) { this.packetLength = packetLength; }
    public void setPacketType(String packetType) { this.packetType = packetType; }
    public void setTrafficType(String trafficType) { this.trafficType = trafficType; }
    public void setPayloadData(String payloadData) { this.payloadData = payloadData; }
    public void setMalwareIndicators(String malwareIndicators) { this.malwareIndicators = malwareIndicators; }
    public void setAnomalyScores(Double anomalyScores) { this.anomalyScores = anomalyScores; }
    public void setAlertsWarnings(String alertsWarnings) { this.alertsWarnings = alertsWarnings; }
    public void setAttackType(String attackType) { this.attackType = attackType; }
    public void setAttackSignature(String attackSignature) { this.attackSignature = attackSignature; }
    public void setActionTaken(String actionTaken) { this.actionTaken = actionTaken; }
    public void setSeverityLevel(String severityLevel) { this.severityLevel = severityLevel; }
    public void setUserInformation(String userInformation) { this.userInformation = userInformation; }
    public void setDeviceInformation(String deviceInformation) { this.deviceInformation = deviceInformation; }
    public void setNetworkSegment(String networkSegment) { this.networkSegment = networkSegment; }
    public void setGeoLocationData(String geoLocationData) { this.geoLocationData = geoLocationData; }
    public void setProxyInformation(String proxyInformation) { this.proxyInformation = proxyInformation; }
    public void setFirewallLogs(String firewallLogs) { this.firewallLogs = firewallLogs; }
    public void setIdsIpsAlerts(String idsIpsAlerts) { this.idsIpsAlerts = idsIpsAlerts; }
    public void setLogSource(String logSource) { this.logSource = logSource; }
}