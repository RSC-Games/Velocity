package com.rsc_games.velocity.audio;

import static org.lwjgl.openal.AL10.AL_BUFFERS_PROCESSED;
import static org.lwjgl.openal.AL10.AL_GAIN;
import static org.lwjgl.openal.AL10.AL_PLAYING;
import static org.lwjgl.openal.AL10.AL_ROLLOFF_FACTOR;
import static org.lwjgl.openal.AL10.AL_SOURCE_STATE;
import static org.lwjgl.openal.AL10.alBufferData;
import static org.lwjgl.openal.AL10.alGetSourcei;
import static org.lwjgl.openal.AL10.alSourcePause;
import static org.lwjgl.openal.AL10.alSourcePlay;
import static org.lwjgl.openal.AL10.alSourceQueueBuffers;
import static org.lwjgl.openal.AL10.alSourceStop;
import static org.lwjgl.openal.AL10.alSourceUnqueueBuffers;
import static org.lwjgl.openal.AL10.alSourcef;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class MusicClip {
    private static final int BUFFER_SIZE = 8192;
    private static final int N_BUF = 5;

    AudioEngine engine;
    WaveDecoder wav;

    int loopIndex;
    int format;

    int[] buffers = new int[N_BUF];
    int source;
    ByteBuffer tempBuffer;

    boolean keepPlaying = true;
    boolean loop;

    /**
     * 
     * @param path
     * @param loop
     * @param loopPoint
     */
    public MusicClip(String path, boolean loop, float loopPoint, float volume) {
        this.engine = AudioEngine.theEngine;
        this.loop = loop;

        try {
            this.wav = new WaveDecoder(path);
            this.format = this.wav.getSampleFormat();
            this.loopIndex = Math.round(this.wav.sampleWidth * this.wav.channels * this.wav.frameRate * loopPoint); 

            this.tempBuffer = ByteBuffer.allocateDirect(BUFFER_SIZE).order(ByteOrder.LITTLE_ENDIAN);
            this.source = this.engine.genSource();

            for (int i = 0; i < buffers.length; i++) {
                buffers[i] = this.engine.genBuffer();

                tempBuffer.position(0);
                this.wav.readInto(tempBuffer);
                alBufferData(buffers[i], this.format, tempBuffer.position(0), this.wav.frameRate);
                this.engine.assertALError();

                alSourceQueueBuffers(source, buffers[i]);
            }

            System.out.printf("bpf %d bbs %d fs %d\n", wav.sampleWidth * wav.channels, wav.sampleWidth, wav.frameRate);

            // make source audible
            alSourcef(source, AL_GAIN, volume);
            this.engine.assertALError();
            alSourcef(source, AL_ROLLOFF_FACTOR, 0f);
            this.engine.assertALError();
        }
        catch (IOException ie) {
            throw new RuntimeException("unable to find audio file " + path);
        }
    }

    void refillBuffer(int bufferID) {
        this.tempBuffer.position(0);
        
        try {
            int remaining = this.wav.readInto(tempBuffer);

            if (remaining < BUFFER_SIZE) {
                System.out.printf("reached eob got bytes %d\n", remaining);

                if (loop) {
                    this.wav.seek(this.loopIndex);
                    remaining += this.wav.readInto(tempBuffer);
                    System.out.printf("rem %d loop %b\n", remaining, this.loop);

                    if (remaining != BUFFER_SIZE)
                        throw new RuntimeException("buffer read mismatch");
                }
                else
                    keepPlaying = false;
            }
            
            alBufferData(bufferID, this.format, tempBuffer.position(0), this.wav.frameRate);
            this.engine.assertALError();
        }
        catch (IOException ie) {
            // piss off
        }
    }

    public void tickRefillBuffers() {
        if (!keepPlaying)
            return;

        while (alGetSourcei(source, AL_BUFFERS_PROCESSED) > 0) {
            int bufferID = alSourceUnqueueBuffers(source);
            this.engine.assertALError();

            this.refillBuffer(bufferID);
            alSourceQueueBuffers(source, bufferID);
            this.engine.assertALError();

            int state = alGetSourcei(source, AL_SOURCE_STATE);
            this.engine.assertALError();

            // fix potentially missed buffer refill deadline pause
            if (state != AL_PLAYING) {
                System.out.printf("source auto-paused; continuing\n");
                play();
            }
        }
    }

    public void play() {
        alSourcePlay(source);
        this.engine.assertALError();
    }

    public void stop() {
        alSourceStop(source);
        this.engine.assertALError();
    }

    public void pause() {
        alSourcePause(source);
        this.engine.assertALError();
    }

    @Override 
    protected void finalize() throws Throwable {
        super.finalize();

        this.stop();
        this.engine.delSource(source);

        for (int i = 0; i < buffers.length; i++)
            this.engine.delBuffer(buffers[i]);
    }
}
