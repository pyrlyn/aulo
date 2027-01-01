# T16.2. Not applicable to the Kotlin code

The `Resampler` was part of the retired Rust workspace. No Kotlin module resamples audio: each voice
of `:aulo-speech-system` plays at its own rate, and the engines take only the pipeline's rate.

Resampling comes back with the capture code of T1.13, whose card now asks for the check of the input
rate.
