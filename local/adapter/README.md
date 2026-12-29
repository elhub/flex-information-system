# Adapter

This is a local implementation of the adapter.

To spin it up, run the following command in the root of the repository:

```bash
./.venv/bin/python local/adapter/main.py
```

The standalone API listens on port 8080. Docker Compose exposes it on port 5001.

A list of accounting points that are already generated using the test data
package can be found in the
[test data docs](https://elhub.github.io/flex-information-system/guides/test-data/).

Example:

<!-- markdownlint-disable MD034 -->
* http://127.0.0.1:5001/accounting_point/707050002000100011

If we want some accounting points that do _not_ exist in the test data package
and thus trigger a new sync, we can use an accounting-point increment above
100 while keeping the user and metering grid area unchanged, then
[calculate a new check digit](https://www.gs1.org/services/check-digit-calculator).

Example:

* http://127.0.0.1:5001/accounting_point/707050002000101018
