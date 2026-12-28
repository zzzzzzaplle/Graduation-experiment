ARG JAVA_BASE_IMAGE=eclipse-temurin:21-jdk-jammy
FROM node:22-bookworm AS node_runtime
FROM ${JAVA_BASE_IMAGE}

RUN sed -i -E 's@http://(archive|security)\.ubuntu\.com/ubuntu/?@http://mirrors.aliyun.com/ubuntu/@g' /etc/apt/sources.list \
    && apt-get -o Acquire::Retries=5 update \
    && apt-get -o Acquire::Retries=5 install -y --no-install-recommends python3 git ripgrep \
    && rm -rf /var/lib/apt/lists/*
COPY --from=node_runtime /usr/local/bin/ /usr/local/bin/
COPY --from=node_runtime /usr/local/lib/node_modules/ /usr/local/lib/node_modules/

# Match the OpenCode version used by the numeval comparison.
ADD https://registry.npmjs.org/opencode-linux-x64-baseline/-/opencode-linux-x64-baseline-1.18.25.tgz /tmp/opencode.tgz
RUN echo "f9bd30ed7c87c745cf4161c19362729976d79f2650d8f8c83eebb86b840981252a1ae1b3d4bd9f940df082965501615486b108afd0c584193702428a36032e47  /tmp/opencode.tgz" | sha512sum -c - \
    && mkdir /tmp/opencode-package \
    && tar -xzf /tmp/opencode.tgz -C /tmp/opencode-package --strip-components=1 \
    && install -m 0755 /tmp/opencode-package/bin/opencode /usr/local/bin/opencode \
    && opencode --version \
    && rm -rf /tmp/opencode.tgz /tmp/opencode-package

COPY iEcoreGen-standalone.jar /opt/iecoregen/iEcoreGen-standalone.jar
COPY gw-testplan-standalone.jar /opt/iecoregen/gw-testplan-standalone.jar
COPY lib/ /workspace/lib/
COPY automation/common.py automation/prepare_inputs.py docker/run_sample.py docker/iecoregen_generate.js docker/gw_testplan.js /opt/iecoregen/
COPY docker/agents/ /opt/iecoregen/agents/
COPY iecoregen-generate/SKILL.md /opt/iecoregen/iecoregen-generate/SKILL.md
ENV PYTHONUNBUFFERED=1
ENTRYPOINT ["python3", "/opt/iecoregen/run_sample.py"]
