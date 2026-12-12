FILESEXTRAPATHS:prepend := "${THISDIR}/chrony:"
PACKAGECONFIG:append:pn-chrony = " privdrop"
SRC_URI += "file://chrony-gvm.conf"
USERADD_PARAM:${PN} = "--system -d / -M --shell /sbin/nologin -g chronyd chronyd;"

do_install:append() {
    if ${@bb.utils.contains('PACKAGECONFIG', 'privdrop', 'true', 'false', d)} && \
       ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'true', 'false', d)}; then
        echo 'd /run/chrony 0770 chronyd chronyd -' >> ${D}${sysconfdir}/tmpfiles.d/chronyd.conf
        echo 'z /run/chrony 0770 chronyd chronyd -' >> ${D}${sysconfdir}/tmpfiles.d/chronyd.conf
    fi
    if [ ${@bb.utils.contains('MACHINE_FEATURES', 'qti-vm-guest', 'True', 'False', d)} = True ]; then
        rm -f ${D}${sysconfdir}/chrony.conf
        install -m 0640 ${UNPACKDIR}/chrony-gvm.conf ${D}${sysconfdir}/chrony.conf
    fi
    chmod 640 ${D}${sysconfdir}/chrony.conf

    # Replace the deny-list with an allow-list
    sed -i '/^CapabilityBoundingSet=/d' ${D}${systemd_unitdir}/system/chronyd.service
    sed -i '/^ExecStart=/a CapabilityBoundingSet=CAP_SYS_TIME CAP_NET_BIND_SERVICE CAP_SETUID CAP_SETGID' \
        ${D}${systemd_unitdir}/system/chronyd.service
    sed -i '/^ExecStart=/a SupplementaryGroups=chronyd' ${D}${systemd_unitdir}/system/chronyd.service

    sed -i '/^ReadWritePaths=/s|\([= ]\)\(${localstatedir}/lib/chrony\)|\1-\2|' \
        ${D}${systemd_unitdir}/system/chronyd.service
}
