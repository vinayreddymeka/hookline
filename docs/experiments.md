# Experiments

Things I broke on purpose, and how I fixed them. Only measured results.

| Date | What I broke | Before | The fix | After |
|---|---|---|---|---|
| 16 Dec 2026 | One URL spelled two ways (`HTTPS://A.com/x` and `https://a.com/x`) in a `HashSet` | 2 entries | `EndpointUrl` lower-cases the scheme and host in its constructor | 1 entry |
