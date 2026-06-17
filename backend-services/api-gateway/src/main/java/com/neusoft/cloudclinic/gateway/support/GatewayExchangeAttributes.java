package com.neusoft.cloudclinic.gateway.support;

public final class GatewayExchangeAttributes {

    public static final String TRACE_ID = GatewayExchangeAttributes.class.getName() + ".TRACE_ID";
    public static final String JWT_CLAIMS = GatewayExchangeAttributes.class.getName() + ".JWT_CLAIMS";
    public static final String RAW_TOKEN = GatewayExchangeAttributes.class.getName() + ".RAW_TOKEN";
    public static final String CLIENT_SESSION_ID = GatewayExchangeAttributes.class.getName() + ".CLIENT_SESSION_ID";

    private GatewayExchangeAttributes() {
    }
}
