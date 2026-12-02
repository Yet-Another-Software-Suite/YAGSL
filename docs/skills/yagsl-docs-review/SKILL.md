---
name: yagsl-docs-review
description: Review or write the YAGSL docs (the GitBook pages under docs/) so a new FRC programmer can get a swerve drive driving from them. Use when adding, editing or reviewing any page under docs/, when restructuring SUMMARY.md, or when someone says the docs are hard to learn from. Checks the learning path, page type, length, examples and YAGSL house style, and reports where a beginner gets stuck.
---

# YAGSL docs review

The docs live in this repository under `docs/yagsl`, a single GitBook space; `docs/gitbook-docs.yaml` describes it.

The docs exist so that a student who has never built a swerve drive can configure it, check the hardware, and drive it, with YAGSL. Accuracy matters, but a page that is accurate and still leaves the reader stuck has failed. Review every page as that student.

## The reader

Assume the reader:

* Knows basic Java (classes, fields, methods).
* Has used WPILib a little, but may not know command-based programming well.
* Does not know swerve kinematics, field-oriented driving, PID or feedforward beyond the names.
* Has swerve modules on a robot (or on a cart) and knows its CAN IDs, or knows where to find them, but has never used YAGSL or the config generator.
* Is often reading on a phone at a build meeting, with a robot that does not drive yet.
* Is a high school student with a short attention span. They skim, and give up at the first wall of text.

If a page needs more than this, it says so at the top and links to where to learn it (WPILib docs for command-based and PID basics, the vendor's docs for its motor controllers and encoders).

## Step 1: Place the page in the learning path

Read `docs/documentation/SUMMARY.md` first (or the `SUMMARY.md` of the space the page is in). Decide which type the page is, and check that it sits in the matching section:

| Type | Answers | Belongs in | Must not contain |
| --- | --- | --- | --- |
| Tutorial | "Teach me, start to finish" | Get started | Options the reader does not need yet, tables of every option |
| How-to | "How do I do X on my robot?" | Fix a problem, or Tune and extend | Background theory beyond a sentence or two, with a link for more |
| Concept | "Why does it work this way?" | How it works | Step-by-step instructions, full option lists |
| Reference | "What does this option do?" | Reference (one page per JSON file or hardware type) | Tutorials, opinions, long stories |

Flag any page that mixes two types. Upgrading pages are how-tos for one move (2026 to 2027), plus the changelog.

## Step 2: Walk the page as the reader

Go through the page top to bottom and ask at each section:

1. **Do I know every word here yet?** Flag terms used before they are explained or linked: swerve module, azimuth (angle) motor, absolute encoder, encoder offset, inversion, conversion factor, module location, field-oriented (field relative), heading, gyro, `deploy/swerve`.
2. **Can I tell what I should see now?** Every tutorial step ends with something the reader can check: it builds, a value shows on the dashboard, the modules point or the robot drives the right way. A step that only adds code with nothing to check is a stuck point.
3. **What do I do if it did not work?** Each tutorial step names the one or two most likely failures and how to fix them (wrong CAN ID or CAN bus, an inverted drive or azimuth motor, a wrong absolute encoder offset, module locations in the wrong order or sign, the JSON files not in `deploy/swerve`, a missing vendordep).
4. **Where do I go next?** GitBook already shows Previous and Next buttons at the end of every page, in table of contents order, so tutorial pages must not add a "Next" section that links the following step. Flag one if you find it. Only the last page of a tutorial, or a page whose next step is somewhere other than the following page in the table of contents, should point the reader on, under a heading that says what it is, such as "Read more" or the step's name.

## Step 3: Check the whole path, not just the page

When reviewing a tutorial or the table of contents, check the reader can get through this whole sequence without leaving the tutorials:

1. Gather the robot's information: modules, motors, encoders, gyro, CAN IDs, gear ratios.
2. Generate the configuration with the config generator, and put it in `deploy/swerve`.
3. Install YAGSL and write the swerve code.
4. Drive in simulation, as early as possible.
5. Check the hardware safely: CAN IDs, inversion, encoder offsets and module locations, with the wheels off the ground.
6. Tune and drive: azimuth gains first, then drive gains, with the numbers to try and what the robot should do.
7. Fix it when it misbehaves: a page that sends each symptom (spinning modules, drift, wrong direction) to its fix.

Any missing step is the most important finding in the review.

## Step 4: Size and repetition

* A tutorial step should be readable in one sitting: aim for under about 1,200 words in one tab.
* A concept page explains one idea. Over about 2,500 words, it is probably several pages.
* A reference page can be long, but every option gets a heading, a one line summary first, then the detail.
* When two pages walk the same check (inversion, offsets), one owns the steps and the other links to it.
* Flag two pages that explain the same confusion in different ways (for example Troubleshooting and Find your problem, or drift causes and the 8 steps). Merge them, or give each a clear different job.

### Easy to scan

Every page, reference pages included, should be quick to read on a phone:

* **Short sentences.** Aim for under about 25 words. Split any sentence over about 35 words.
* **Short paragraphs.** Split a paragraph over about 70 words, or turn it into bullets or numbered steps. One idea per bullet.
* **Lists, not long sentences.** Three or more items, options or cases in one sentence become a bulleted list.
* **Plain words.** Write "use", not "utilize", "start from", not "seed", and "isn't", not "is not". Explain a term the first time it appears.
* **Tables only for short cells,** such as numbers, names, units and ✅ / ⚠️ comparison grids. A table with a sentence in any cell scrolls sideways on a phone: make it a list, with the first column in bold (`**name**: what it does`). When a table becomes a list, update text that points at it ("the table below", "each row", "the Download column").
* **Keep every fact and link** when shortening. Split and reword, don't cut content.

A wall of text or a wide prose table on a tutorial or how-to page is **Major**: the reader stops there.

### Steps: steppers first, sub-step pages for complex work

Anything the reader does in order, such as setup steps, a tuning sequence or checks on the robot, goes in a GitBook stepper on the page, not in numbered headings:

```markdown
{% stepper %}
{% step %}
### Turn the wheels

What to do, then **Check it:** what the reader should see.
{% endstep %}

{% step %}
### Tune the azimuth kP

...
{% endstep %}
{% endstepper %}
```

* **Prefer one page with a stepper.** If the steps fit in one sitting (the sizes above), keep them on one page. A how-to with three to eight steps belongs on one page.
* **Split into sub-step pages only for complex work:** when a single step needs its own code tabs and a complete file, or the steps together are far too long for one page. Get started does this: each step of Your first swerve robot has its own page. Each sub-step page still puts its own parts in a stepper.
* **Step headings have no numbers.** The stepper numbers the steps, so `### Turn the wheels`, not `### 1. Turn the wheels`. Inside a step, a further heading goes one level down (`####`).
* **Each step ends with something to check,** as Step 2 asks.
* **Tabs can go inside a step, but tabs cannot go inside tabs.** For a stepper inside a tab (one per framework, or per motor controller), flatten any code-language tabs in its steps into a short list or separate code blocks.
* **Keep what is not a step outside the stepper:** "Before you start", "The complete file", "Check it", "What you should see" and "If it did not work".
* **Point at a step by its name, not its number,** such as "as in [Tune the azimuth kP](#tune-the-azimuth-kp)": the numbers move when a step is added.

Flag numbered headings (`## 1. ...`) for ordered steps as **Minor**. Flag a short sequence spread across several pages, or a long one crammed into a single stepper, as **Major**.

## Step 5: Examples

* Every code block compiles as shown, or says clearly that it is a fragment and where it goes.
* Every tutorial has a complete file at the end, with imports.
* Commands v2 and Commands v3 tabs agree, apart from the documented differences.
* Every JSON snippet is valid JSON, says which file under `deploy/swerve` it goes in, and uses field names from the Reference pages.
* Placeholder gains, offsets and ratios are called out as placeholders, with where the reader finds the real value.

## Step 6: YAGSL house style

These apply to every page:

* No em dashes. Use a comma, colon, parentheses or a new sentence.
* Example robot code uses the `first.robot` package with `first/Main.java`, never `frc.robot`.
* Say SystemCore, never RIO or roboRIO.
* Check pages at phone width (GitBook's preview, narrowed): no table or text should scroll the page sideways.
* Describe how the current code works, plainly. Never write "needs a release newer than X" or "in releases greater than X". Mention a gap until the next release in the PR, not on the page.
* Past changelog entries are a record of each release: fix their formatting, but don't rewrite them.
* Configuration lives in JSON files under `deploy/swerve`; name the file every time a page changes a value, and link its Reference page.
* Point readers to the config generator (config.yagsl.com) for new configurations instead of hand-writing JSON.
* Swerve examples use `drive.getField2d()`, never a new `Field2d`.
* Commands v3 code uses `while (true)` with `yield` coroutines, never `runRepeatedly` or Commands v2 decorator chains.
* Java signatures take WPILib `Measure` types, never `double` for physical quantities.
* Images have alt text that describes what the reader should notice.
* Link text names the destination ("Determine inversion"), never "here".

## Report

Report findings as a table, worst first:

| Severity | Page | Where | Stuck point | Fix |
| --- | --- | --- | --- | --- |

Severity:

* **Blocker:** the reader cannot continue (a missing step in the path, code that does not compile, a step with no way to check it worked).
* **Major:** the reader continues but is confused or learns the wrong thing (an unexplained term, a page in the wrong section, a mixed-type page).
* **Minor:** style, length or house-style issues.

End with the single change that would help the most readers, if only one gets made.

When asked to fix rather than review, make the Blocker and Major fixes, keep the page's existing tabs and structure, and follow the house style above.
