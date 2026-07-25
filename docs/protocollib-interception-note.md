# ProtocolLib Interception Clarification

InteractiveHolograms contains **zero ProtocolLib dependencies, zero ProtocolLib imports, and zero ProtocolLib API calls**.

## Global Netty Channel Interception

If ProtocolLib is installed on a server alongside plugins that hook into it (such as WildStacker's `ProtocolLibHook`), ProtocolLib's global Netty channel injector intercepts all outbound channel writes at the network layer.

Therefore, seeing ProtocolLib in a Spark performance stack does not mean InteractiveHolograms calls ProtocolLib API; it indicates that third-party plugins on the server are observing all outbound server packets via ProtocolLib.
