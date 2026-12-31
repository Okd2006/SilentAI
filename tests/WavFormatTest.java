package com.silentai.app;
import java.io.*;
import java.nio.*;
public class WavFormatTest {
    static void check(boolean value,String label){if(!value)throw new AssertionError(label);System.out.println("PASS: "+label);}
    public static void main(String[] args)throws Exception{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        WavFormat.header(new DataOutputStream(bytes),8001);
        byte[] b=bytes.toByteArray();ByteBuffer v=ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
        check(b.length==44,"44-byte WAV header");
        check(new String(b,0,4).equals("RIFF"),"RIFF signature");
        check(v.getInt(4)==36+8001+1,"RIFF length includes odd-byte padding");
        check(v.getShort(22)==1&&v.getInt(24)==8000&&v.getShort(34)==8,"mono 8kHz PCM8");
        check(v.getInt(40)==8001,"data length excludes padding");
        check(WavFormat.pcm8(Short.MIN_VALUE)==0&&WavFormat.pcm8((short)0)==128&&WavFormat.pcm8(Short.MAX_VALUE)==255,"PCM16 to unsigned PCM8");
        check(WavFormat.MAX_SAMPLES+44<2_000_000,"60-second maximum under provider size limit");
    }
}
