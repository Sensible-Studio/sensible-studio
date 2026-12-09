---
title: Sensible Studio on GitHub
description: Where to find Sensible Studio: the source code, the releases, the Docker image and the issue tracker on GitHub, the documentation, and the Weekender demo site with its project.
layout: landing
---

:::hero
eyebrow: Open source · Apache License 2.0
title: Everything in one place
text: Sensible Studio and its demo site are developed in the open, on GitHub. Here is where to get it, where to read about it, and where to ask.
primary: Download | https://github.com/Sensible-Studio/sensible-studio/releases/latest
secondary: Source code | https://github.com/Sensible-Studio/sensible-studio
:::

## Sensible Studio

:::cards
- [Source code](https://github.com/Sensible-Studio/sensible-studio): The whole product: the Sling application, the authoring interface, the media service and the Live cache, with the build that makes a release.
- [Releases](https://github.com/Sensible-Studio/sensible-studio/releases/latest): Ready archives for Linux (x64) and macOS (Apple silicon), with a checksum and the notes of each version.
- [Docker image](https://github.com/Sensible-Studio/sensible-studio/pkgs/container/sensible-studio): ghcr.io/sensible-studio/sensible-studio, for Intel and ARM machines: an author instance with the demo site in one command.
- [Issues](https://github.com/Sensible-Studio/sensible-studio/issues): Report a bug, ask for something missing, or see what is being worked on.
:::

Try it with Docker:

```
docker run -d --name sensible-studio -p 4502:4502 -v studio-data:/var/lib/sensible-studio ghcr.io/sensible-studio/sensible-studio
```

Then open `http://localhost:4502` and sign in as `admin`, password `admin`.

## The demo site

:::cards
- [Weekender source](https://github.com/Sensible-Studio/weekender): The demo site as an AEM project: core bundle, components, templates, content and fragments, to read or to copy.
- [Weekender releases](https://github.com/Sensible-Studio/weekender/releases/latest): The demo site in one package (weekender.all), to install on an instance of your own.
- [Visit the demo site](https://demo.sensiblestudio.io/): Weekender as visitors see it, served by a publish instance and the Live cache.
:::

## Read

:::cards
- [Documentation](https://docs.sensiblestudio.io/en.html): The guides for authors, and for developers and operators.
- [Install and run](https://docs.sensiblestudio.io/en/getting-started/install.html): Docker, a release archive, building from source, a publish instance and the Live cache.
- [Run an existing AEM project](https://docs.sensiblestudio.io/en/developer/aem-projects.html): What installs as it is, what has another name, and how to check a project before moving it.
:::

Sensible Studio is released under the Apache License 2.0; Weekender is under the MIT License.
