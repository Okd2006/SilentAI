package com.silentai.app;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import java.io.File;
import java.io.RandomAccessFile;

/** Only records the user's foreground microphone during explicit greeting setup. */
final class GreetingRecorder {
    private final AudioRecord mic;
    private final File pending;
    private final Thread thread;
    private volatile boolean running=true, valid=false;
    GreetingRecorder(File pending)throws Exception{
        this.pending=pending;
        int min=AudioRecord.getMinBufferSize(WavFormat.SAMPLE_RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
        if(min<=0)throw new IllegalStateException("8 kHz microphone is unavailable");
        mic=new AudioRecord(MediaRecorder.AudioSource.MIC,WavFormat.SAMPLE_RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,4096));
        if(mic.getState()!=AudioRecord.STATE_INITIALIZED){mic.release();throw new IllegalStateException("Microphone unavailable");}
        try{mic.startRecording();if(mic.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IllegalStateException("Microphone could not start");}
        catch(Exception e){mic.release();throw e;}
        thread=new Thread(this::capture,"silentai-greeting");
        thread.start();
    }
    private void capture(){
        int count=0;
        try(RandomAccessFile file=new RandomAccessFile(pending,"rw")){
            file.setLength(0);WavFormat.header(file,0);
            short[] input=new short[1024];byte[] output=new byte[input.length];
            while(running&&count<WavFormat.MAX_SAMPLES){
                int got=mic.read(input,0,Math.min(input.length,WavFormat.MAX_SAMPLES-count));
                if(got<0){if(running)throw new IllegalStateException("Read failed");break;}
                for(int i=0;i<got;i++)output[i]=(byte)WavFormat.pcm8(input[i]);
                file.write(output,0,got);count+=got;
            }
            if((count&1)!=0)file.writeByte(0);
            file.seek(0);WavFormat.header(file,count);
            valid=count>=WavFormat.SAMPLE_RATE/2;
        }catch(Exception e){valid=false;}
        finally{running=false;try{mic.stop();}catch(Exception ignored){}mic.release();}
    }
    boolean stopAndSave(File greeting){
        running=false;
        try{mic.stop();}catch(Exception ignored){}
        try{thread.join(1500);}catch(InterruptedException e){Thread.currentThread().interrupt();return false;}
        if(thread.isAlive())return false;
        if(!valid){pending.delete();return false;}
        return pending.renameTo(greeting);
    }
}
