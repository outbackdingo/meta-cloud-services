DESCRIPTION = "A tool for discovering and configuring services in your infrastructure"
HOMEPAGE = "https://www.consul.io/"
LICENSE = "MPL-2.0 & BSD & Apache-2.0 & BSD-2-Clause & MIT"
LIC_FILES_CHKSUM = "file://${GO_INSTALL}/LICENSE;md5=ae715d918e7e66fd3aaecde1191d00ca"

GO_IMPORT = "github.com/hashicorp/consul"
GO_INSTALL = "src/${GO_IMPORT}/"

SRC_URI = "git://${GO_IMPORT}.git;tag=v1.21.5;nobranch=1;protocol=https;destsuffix=${GO_SRCURI_DESTSUFFIX} \
           file://consul.service \
          "
SRCREV = "3261d11abc0ae8fa92ac15acff71192ee026abf4"
PV = "1.21.5+git"

export GO111MODULE = "on"

inherit systemd go

RDEPENDS:${PN}-dev:append = " bash"

# Besides the hosts specified in goarch, we do not build for mips.
COMPATIBLE_HOST:mipsarch = "null"

SYSTEMD_SERVICE:${PN} = "consul.service"
SYSTEMD_AUTO_ENABLE:${PN} = "disable"

# Go needs network access to fetch the module dependencies.
do_compile[network] = "1"

do_compile() {
    cd ${GO_INSTALL}
    ${GO} build -o consul ./
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${GO_INSTALL}consul ${D}${bindir}/consul

    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${UNPACKDIR}/consul.service ${D}${systemd_unitdir}/system/consul.service
}

FILES:${PN} += "${systemd_unitdir}/system"

# For i586, executable consul contains textrel
INSANE_SKIP:${PN} += "textrel"