# T12.2. Not needed

Not needed since decision D2 was revised (spec §17 D2, D12): the client is Kotlin on every platform and calls `:shared` directly, so there is no C ABI and no Swift or C# binding to generate.

The one rule worth keeping, no logic in the platform hosts, is in spec §12.
