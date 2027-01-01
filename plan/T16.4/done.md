# T16.4. Not applicable to the Kotlin code

The macOS recognizer with a queue of partials was part of the retired Rust workspace;
`:aulo-speech-system` has no speech-to-text yet. The Kotlin engines that exist keep one latest result
instead of a queue, and `HelperStt.poll` drops a partial that arrives after `finish`.

The recognizer comes back in T7.8, whose card now asks for a test of this order.
