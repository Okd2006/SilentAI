package com.silentai.app;
import java.io.DataOutput;
import java.io.IOException;

/** 8 kHz, mono, unsigned PCM8 RIFF/WAV for telephony greetings. */
final class WavFormat {
    static final int SAMPLE_RATE=8000;
    static final int MAX_SAMPLES=SAMPLE_RATE*60;
    static int pcm8(short sample){return (sample+32768)>>>8;}
    static void header(DataOutput out,int samples)throws IOException{
        if(samples<0||samples>MAX_SAMPLES)throw new IllegalArgumentException("Invalid greeting length");
        out.writeBytes("RIFF");le32(out,36+samples+(samples&1));out.writeBytes("WAVE");
        out.writeBytes("fmt ");le32(out,16);le16(out,1);le16(out,1);
        le32(out,SAMPLE_RATE);le32(out,SAMPLE_RATE);le16(out,1);le16(out,8);
        out.writeBytes("data");le32(out,samples);
    }
    private static void le16(DataOutput out,int n)throws IOException{out.writeByte(n);out.writeByte(n>>>8);}
    private static void le32(DataOutput out,int n)throws IOException{le16(out,n);le16(out,n>>>16);}
}
