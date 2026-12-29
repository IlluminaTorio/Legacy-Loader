package com.legacybridge.bridge;
public final class LegacyStationPipeWire {
    public static final String HELLO="LL:BCPipeHello",ACK="LL:BCPipeAck",READY="LL:BCPipeReady",STATE="LL:BCPipeState";
    public static final int VERSION=1,HELLO_BYTES=41,ACK_BYTES=49,HEADER_BYTES=24,MAX_PACKET_BYTES=HEADER_BYTES+LegacyStationPipeCodec.MAX_BYTES;
    private LegacyStationPipeWire(){}
    public static boolean channel(String s){return HELLO.equals(s)||ACK.equals(s)||READY.equals(s)||STATE.equals(s);}
}
