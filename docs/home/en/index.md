---
title: Sensible Studio
description: Sensible Studio is an open source content management system that runs your AEM projects as they are: pages, components, media, publishing and a cache of its own, on Apache Sling. Download it, or run it with Docker.
layout: landing
---

:::hero
eyebrow: Open source · Apache License 2.0
title: The content platform that runs your AEM projects
text: Sensible Studio installs the bundles, components and content packages of an Adobe Experience Manager project as they are, on Apache Sling and Jackrabbit Oak. Authors get one fast window for pages, media and publishing; developers keep the project they have.
primary: Download | https://github.com/Sensible-Studio/sensible-studio/releases/latest
secondary: See the demo site | https://demo.sensiblestudio.io/
note: For Linux and macOS with Java 21, or anywhere Docker runs.
image: images/home-editor.webp | The page editor of Sensible Studio, with an article of the Weekender demo site open
wide: true
:::

## Get it running

### With Docker

The simplest way to try it: one command gives you an author instance with the Weekender demo site, for Intel and ARM machines alike.

```
docker run -d --name sensible-studio -p 4502:4502 -v studio-data:/var/lib/sensible-studio ghcr.io/sensible-studio/sensible-studio
```

The first start takes two or three minutes. Then open `http://localhost:4502` and sign in as `admin`, password `admin`. The content is kept in the Docker volume `studio-data` between restarts.

### From a release

Download the archive for your system from the [releases](https://github.com/Sensible-Studio/sensible-studio/releases/latest), unpack it, and start. It needs Java 21 and nothing else.

```
tar -xzf sensible-studio-<version>-linux-x64.tar.gz
cd sensible-studio-<version>-linux-x64
bin/studio setup --demo
bin/studio start
```

The [installation guide](https://docs.sensiblestudio.io/en/getting-started/install.html) covers a publish instance, the Live cache in front of it, building from source and running on a server.

## What is in it

:::cards
- [Pages and the page editor](https://docs.sensiblestudio.io/en/author/page-editor.html): Edit in place, drag components, lay out for each screen size, preview as a visitor, and keep every version.
- [Media](https://docs.sensiblestudio.io/en/author/media.html): Images, video and documents with renditions made by a native service, focus crops, metadata and delivery by URL.
- [Content Fragments](https://docs.sensiblestudio.io/en/author/content-fragments.html): Structured content on models of your own, for pages and for applications over GraphQL.
- [Several sites and languages](https://docs.sensiblestudio.io/en/author/sync.html): Linked copies per country or brand, kept in sync, and translations by a provider of your choice.
- [Flows, releases and publishing](https://docs.sensiblestudio.io/en/author/publishing.html): Reviews that land in an Inbox, releases that go live on a date, publishing with what a page needs.
- [The Live cache](https://docs.sensiblestudio.io/en/developer/live-cache.html): A cache in front of the live site that knows what each publication changes, and tells a CDN.
- [Personalization and forms](https://docs.sensiblestudio.io/en/author/personalization.html): A different experience for each audience, measured against a goal; forms built from components.
- [APIs and your own code](https://docs.sensiblestudio.io/en/developer/apis.html): Sling's HTTP API, GraphQL, OAuth for applications, and OSGi bundles of your own: flow steps, servlets, translation providers.
:::

## Built for a day's work

The interface is one window that works like a browser. Pages, media, the Inbox and the tools open in tabs; two of them sit side by side when you compare or copy; tomorrow the tabs you left are still there. Every console has the same three parts: the tree on the left, the list in the middle, and the inspector on the right with the properties, the timeline and the references of what is selected. Everything has a keyboard shortcut, and the command palette (⌘K) finds a page, a file or a tool by its name.

The look is quiet on purpose: neutral surfaces, one accent colour, dense lists that stay readable, and three themes to choose from, Proof, Ledger and Night Desk.

![Pages: the site's tree in columns, and the inspector of the selected page](images/home-pages.webp)

![Three tabs, the first split in two: the magazine's pages on the left, the article's linked copy on the right](images/home-tabs.webp)
![Layout mode in the page editor: the columns of a container, and the handles of the selected component](images/home-layout.webp)

In the page editor, **Layout mode** shows the page's grid. Drag the edge of a component to give it more or fewer columns, for each screen size apart, or hide it where it does not fit; **Viewport** shows the page as a phone or a tablet sees it.

## Your AEM project, as it is

A project built for AEM is its OSGi bundles, its HTL components and dialogs, and its content packages. Sensible Studio reads the same format: the Core Components, editable templates and policies, the Sling Models, the workflow API, content fragment models and GraphQL. Adobe's WKND reference site and the Core Components are the test it has to pass on every change.

What is different is everything a person touches: an authoring interface written for people who use it all day, a media service, publishing and a cache server of its own. [Run an existing AEM project](https://docs.sensiblestudio.io/en/developer/aem-projects.html) says what installs as it is, what has another name, and how to check a project before moving it.

## The demo site

Weekender is a travel magazine built the way an AEM project is built: a core bundle, components on the Core Components, editable templates, content fragments and experience fragments, in several countries and languages. Its texts are its own and its photos are freely licensed.

:::cards
- [Visit the demo site](https://demo.sensiblestudio.io/): Weekender as visitors see it, served by Sensible Studio's publish instance and Live cache.
- [Weekender on GitHub](https://github.com/Sensible-Studio/weekender): The project's source and its releases, to install on your own instance or to read as an example.
:::

![Media: the photos of an article, with a content fragment beside them](images/home-media.webp)

## Everything in one place

:::cards
- [Source code](https://github.com/Sensible-Studio/sensible-studio): The whole product on GitHub: the Sling application, the authoring interface, the media service and the Live cache, with the build that makes a release.
- [Releases](https://github.com/Sensible-Studio/sensible-studio/releases/latest): Ready archives for Linux (x64) and macOS (Apple silicon), with a checksum and the notes of each version.
- [Docker image](https://github.com/Sensible-Studio/sensible-studio/pkgs/container/sensible-studio): ghcr.io/sensible-studio/sensible-studio, for Intel and ARM machines: an author instance with the demo site in one command.
- [Issues](https://github.com/Sensible-Studio/sensible-studio/issues): Report a bug, ask for something missing, or see what is being worked on.
- [Documentation](https://docs.sensiblestudio.io/en.html): Installing and running, a guide for authors, and one for developers and operators.
- [Demo site](https://demo.sensiblestudio.io/): Weekender as visitors see it, served by a publish instance and the Live cache.
- [Weekender source](https://github.com/Sensible-Studio/weekender): The demo site as an AEM project: core bundle, components, templates, content and fragments, to read or to copy.
- [Weekender releases](https://github.com/Sensible-Studio/weekender/releases/latest): The demo site in one package (weekender.all), to install on an instance of your own.
:::

## Open source

Sensible Studio is released under the Apache License 2.0; Weekender is under the MIT License.

The photos in the pictures on this site are from Wikimedia Commons, under free licences; their authors are credited in [Weekender's list of images](https://github.com/Sensible-Studio/weekender/blob/main/IMAGES.md).
