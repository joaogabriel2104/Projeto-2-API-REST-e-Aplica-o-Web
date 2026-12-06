package com.projeto2.api_ataques.dto;

import com.projeto2.api_ataques.model.AtaqueCibernetico;
import java.time.LocalDateTime;

public record AtaqueRequest(
        LocalDateTime timestamp,
        String sourceIpAddress,
        String destinationIpAddress,
        Integer sourcePort,
        Integer destinationPort,
        String protocol,
        Integer packetLength,
        String packetType,
        String trafficType,
        String payloadData,
        String malwareIndicators,
        Double anomalyScores,
        String alertsWarnings,
        String attackType,
        String attackSignature,
        String actionTaken,
        String severityLevel,
        String userInformation,
        String deviceInformation,
        String networkSegment,
        String geoLocationData,
        String proxyInformation,
        String firewallLogs,
        String idsIpsAlerts,
        String logSource) {

    public AtaqueCibernetico toEntity() {
        AtaqueCibernetico ataque = new AtaqueCibernetico();
        applyTo(ataque);
        return ataque;
    }

    public void applyTo(AtaqueCibernetico ataque) {
        ataque.setTimestamp(timestamp);
        ataque.setSourceIpAddress(sourceIpAddress);
        ataque.setDestinationIpAddress(destinationIpAddress);
        ataque.setSourcePort(sourcePort);
        ataque.setDestinationPort(destinationPort);
        ataque.setProtocol(protocol);
        ataque.setPacketLength(packetLength);
        ataque.setPacketType(packetType);
        ataque.setTrafficType(trafficType);
        ataque.setPayloadData(payloadData);
        ataque.setMalwareIndicators(malwareIndicators);
        ataque.setAnomalyScores(anomalyScores);
        ataque.setAlertsWarnings(alertsWarnings);
        ataque.setAttackType(attackType);
        ataque.setAttackSignature(attackSignature);
        ataque.setActionTaken(actionTaken);
        ataque.setSeverityLevel(severityLevel);
        ataque.setUserInformation(userInformation);
        ataque.setDeviceInformation(deviceInformation);
        ataque.setNetworkSegment(networkSegment);
        ataque.setGeoLocationData(geoLocationData);
        ataque.setProxyInformation(proxyInformation);
        ataque.setFirewallLogs(firewallLogs);
        ataque.setIdsIpsAlerts(idsIpsAlerts);
        ataque.setLogSource(logSource);
    }
}