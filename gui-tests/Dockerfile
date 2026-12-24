# A computer with a screen that nobody sees: the GUI tests move its mouse and type on its keyboard.
FROM eclipse-temurin:21-jdk-noble

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        fontconfig fonts-dejavu-core libxext6 libxi6 libxrender1 libxtst6 openbox xvfb \
    && rm -rf /var/lib/apt/lists/* \
    && install -d -m 1777 /tmp/.X11-unix \
    && useradd --create-home tester \
    && install -d -o tester -g tester /home/tester/.m2 /home/tester/work

USER tester
WORKDIR /home/tester/work
COPY run.sh /usr/local/bin/run-gui-tests

CMD ["sh", "/usr/local/bin/run-gui-tests"]
