package dk.tiltparty.game;

import android.content.Context;
import android.media.*;
import android.os.*;
import android.graphics.*;
import android.view.View;
import java.util.Random;

// Short UI effects generated locally so there are no asset downloads.
final class Effects {
 private static final int RATE=24000;
 private final AudioTrack[] sounds=new AudioTrack[4];
 private final Vibrator vibrator;
 Effects(Context context){
  vibrator=(Vibrator)context.getSystemService(Context.VIBRATOR_SERVICE);
  for(int i=0;i<4;i++){
   try{sounds[i]=make(i);}catch(RuntimeException unavailable){/* Sound is optional. */}
  }
 }
 private AudioTrack make(int n){
  int samples=RATE*new int[]{156,76,185,470}[n]/1000;
  short[] wave=new short[samples];
  double phase=0;
  for(int i=0;i<samples;i++){
   double t=(double)i/RATE,f=(double)i/samples;
   double pitch=n==0?430-270*f:n==1?740-280*f:n==2?520+690*f:420+540*Math.sqrt(f);
   phase+=2*Math.PI*pitch/RATE;
   double amplitude=Math.min(1,t*350)*Math.pow(1-f,1.7);
   double value=Math.sin(phase)+.18*Math.sin(2*phase);
   if(n==3)value=.65*value+.3*Math.sin(phase*1.5)+.2*Math.sin(phase*2.01);
   wave[i]=(short)(amplitude*value*15700);
  }
  AudioTrack sound=new AudioTrack.Builder()
   .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
   .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
   .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(samples*2).build();
  if(sound.write(wave,0,samples)!=samples){sound.release();return null;}
  return sound;
 }
 void play(int event){
  AudioTrack track=sounds[event+1];
  if(track==null)return;
  try{
   if(track.getPlayState()==AudioTrack.PLAYSTATE_PLAYING)track.stop();
   track.setPlaybackHeadPosition(0);track.play();
  }catch(IllegalStateException ignored){}
 }
 void pulse(int event){
  if(vibrator==null||!vibrator.hasVibrator())return;
  try{
   vibrator.vibrate(event==1?VibrationEffect.createOneShot(38,VibrationEffect.DEFAULT_AMPLITUDE):
    VibrationEffect.createWaveform(event<0?new long[]{0,22,55,22}:new long[]{0,70,65,90},-1));
  }catch(SecurityException ignored){}
 }
 void close(){for(AudioTrack sound:sounds)if(sound!=null)sound.release();}
 static class Confetti extends View {
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  final float[][] flakes=new float[64][5];
  final int[] colors={0xfff85891,0xffffbf36,0xff58d7ef,0xffb6ef43,0xff946bff};
  long start=-1;
  Confetti(Context c){
   super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
   Random rand=new Random();
   for(float[] flake:flakes)for(int j=0;j<5;j++)flake[j]=rand.nextFloat();
  }
  protected void onDraw(Canvas canvas){
   long now=SystemClock.uptimeMillis();if(start<0)start=now;
   float t=(now-start)/1000f;
   if(t>2.3f){setVisibility(GONE);return;}
   float density=getResources().getDisplayMetrics().density;
   for(int i=0;i<flakes.length;i++){
    float[] f=flakes[i];float age=t-f[0]*.32f;
    if(age<0)continue;
    float x=(i%2==0?1:-1)*getWidth()*(.56f-age*(.2f+.62f*f[1]));
    float y=getHeight()*(.52f-age*(.7f+.67f*f[2])+.86f*age*age);
    canvas.save();canvas.translate(getWidth()/2f+x,y);canvas.rotate(360*(age+f[4]));
    canvas.scale(density,density*(float)Math.cos(age*9+f[3]*6));
    paint.setColor(colors[i%colors.length]);canvas.drawRoundRect(-3,-6,3,6,1,1,paint);canvas.restore();
   }
   postInvalidateOnAnimation();
  }
 }
}
