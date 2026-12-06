# Security policy

## Supported versions

Only the latest release on the [Releases page](https://github.com/drrhaos/tpms/releases) gets security fixes. Please update before reporting.

## What counts as a security problem

TPMS Monitor runs on car head units and phones with access to USB devices, notifications and drawing over other apps. Please report privately anything that could let another app or a nearby device:

- trigger, hide or silence tyre alerts, or show false pressure readings;
- use TPMS Monitor's exported components (USB attach handling, boot and notification receivers, widgets) to start, stop or control it;
- read data it should not (diagnostic reports, settings exports, logs);
- abuse its permissions (USB access, "display over other apps", full-screen notifications).

A bug where the app simply misses an alert or loses the dongle after sleep is important, but it is a normal bug: use the *Bug report* issue form.

## How to report

Use GitHub's private reporting: open the repository's **Security** tab and choose **Report a vulnerability**. Only the maintainer sees the report.

If that button is not available, open a regular issue that says only that you have a security report and asks for a private channel — without any details of the problem.

Please include the app version, device and Android version, steps to reproduce, and what an attacker could achieve.

## What to expect

- An acknowledgement within 7 days.
- An assessment and, if the report is confirmed, a plan for the fix within 30 days.
- Credit in the release notes if you want it.

Please do not disclose the problem publicly until a fixed release is out.
