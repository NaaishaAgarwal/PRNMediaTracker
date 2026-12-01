# Personal sample library

The app starts with 75 examples selected from the supplied Goodreads and Netflix exports.

| Collection | Books | Movies | TV shows | Total |
| --- | ---: | ---: | ---: | ---: |
| Completed | 25 | 15 | 10 | 50 |
| Planned | 15 | 5 | 5 | 25 |

## How the examples were selected

- Completed books come only from the Goodreads `read` shelf. The 25 most recently read entries with complete year and page fields were selected. Currently-reading and did-not-finish shelves were excluded.
- Planned books come only from the Goodreads `to-read` shelf.
- Goodreads ratings are preserved, including fractional ratings. A Goodreads rating of 0 means unrated, not a zero-star review.
- Book years and page counts use the exported edition, with original publication year used only if the edition year is missing. Genres are not exported: novels use the broad label Fiction, and The Mountain Is You uses Self-help.
- Completed movies occur in the Netflix history. The CSV has only Title and Date, so completion is an assumption for these demo entries; there is no finish flag or viewing duration in the file.
- Every completed TV show has the full published number of distinct episode entries in the history, including its finale. This is strong completion evidence, but does not prove every episode was watched to the end. Rewatches do not create duplicate media.
- Netflix items and recommendations remain unrated. No ratings were invented.
- Recommendations are inferred from the supplied viewing history and were checked to be absent from that export. They are not claims about current Netflix availability.
- Maxton Hall covers season 1 only (six episodes), not the whole ongoing series. No Good Nick has one season split into two Netflix parts.
- Recommendation and TBR entries are interleaved in Planned, starting with The Midnight Library. The underlying data structure remains last-in, first-out.
- The selected data is embedded in `src/service/SampleLibrary.java`; the app does not need the original files in Downloads. Reviews, private notes, ISBNs, and the complete viewing history are not copied.
- Each launch creates a fresh sample library. Session changes are not saved. Run `./run.sh --empty` to start without examples. `new Library()` remains empty for normal unit tests.

## Completed books

Source: `goodreads_library_export.csv`, matched by Book Id. Values below identify the exact source rows.

| Title | Book Id | Date read | Your rating |
| --- | --- | --- | ---: |
| Grim Tidings (Ghosted, #2) | 243395030 | 2026/10/23 | 5.0 |
| Chained (A Choice of Light and Dark, #1) | 150297491 | 2026/10/18 | 2.5 |
| Daggermouth (The Heart, #1) | 247928235 | 2026/10/13 | 5.0 |
| The Sixth Faction (The Sixth Faction, #1) | 248137861 | 2026/10/07 | 3.75 |
| Mad as Hell (Mad World, #2) | 59616619 | 2026/09/30 | 3.0 |
| Mad World (Mad World, #1) | 57735319 | 2026/09/30 | 3.0 |
| 72 Hours of You | 244720507 | 2026/09/17 | 5.0 |
| Daybreak (Sorrowsong University, #2) | 243315086 | 2026/09/13 | 5.0 |
| Nightshade (Sorrowsong University, #1) | 229003381 | 2026/09/12 | 5.0 |
| The Devil's Den (De Kysa Mafia #1) | 123844950 | 2026/09/06 | 3.0 |
| Nobody in Particular | 217420712 | 2026/09/05 | 3.0 |
| Souls In Ruin | 248944639 | 2026/09/03 | 3.0 |
| The Favorites | 211399784 | 2026/08/29 | 4.0 |
| The Mountain Is You: Transforming Self-Sabotage Into Self-Mastery | 53642699 | 2026/08/27 | 5.0 |
| And So The Breaking Begins (Mindbreaker Duet #1; An Age of War and Prophecy #3) | 239702507 | 2026/08/20 | 4.0 |
| The Naturals (The Naturals, #1) | 13597723 | 2026/08/18 | 5.0 |
| Between Tides & Thunder | 247056257 | 2026/08/17 | 5.0 |
| A Magic So Deadly (Kingdom of Dark Magic, #2) | 236933692 | 2026/08/09 | 5.0 |
| A Bargain So Bloody (Kingdom of Dark Magic, #1) | 231512101 | 2026/08/09 | 4.0 |
| Cinder  (MC Fables, #2) | 239150443 | 2026/07/27 | 3.0 |
| A Thousand Perfect Lies | 239669721 | 2026/07/15 | 3.0 |
| Chained Hands (Keir & Sailor Duet #1; Chained Hearts Duets, #1) | 59029074 | 2026/07/14 | 3.0 |
| The Poison Daughter | 230848723 | 2026/07/08 | 5.0 |
| Bloodworth and Grave | 247751000 | 2026/07/03 | 4.0 |
| The Stopover (The Miles High Club #1) | 224003792 | 2026/06/27 | 3.0 |

## Completed movies

Source: `NetflixViewingHistory.csv`. The date is the most recent matching movie row. Links supply public year, director, runtime, and genre metadata.

| Movie and metadata source | Viewed |
| --- | --- |
| [Set It Up](https://en.wikipedia.org/wiki/Set_It_Up) | 8/12/26 |
| [Candy Jar](https://en.wikipedia.org/wiki/Candy_Jar) | 8/8/26 |
| [The Kissing Booth](https://en.wikipedia.org/wiki/The_Kissing_Booth) | 8/7/26 |
| [Moxie](https://en.wikipedia.org/wiki/Moxie_(film)) | 7/18/26 |
| [The Adam Project](https://en.wikipedia.org/wiki/The_Adam_Project) | 7/8/26 |
| [The Wedding Date](https://en.wikipedia.org/wiki/The_Wedding_Date) | 6/12/26 |
| [The Proposal](https://en.wikipedia.org/wiki/The_Proposal_(2009_film)) | 5/5/26 |
| [To All the Boys I've Loved Before](https://en.wikipedia.org/wiki/To_All_the_Boys_I%27ve_Loved_Before_(film)) | 3/9/26 |
| [To All the Boys: P.S. I Still Love You](https://en.wikipedia.org/wiki/To_All_the_Boys:_P.S._I_Still_Love_You) | 3/9/26 |
| [To All the Boys: Always and Forever](https://en.wikipedia.org/wiki/To_All_the_Boys:_Always_and_Forever) | 10/9/25 |
| [Along for the Ride](https://en.wikipedia.org/wiki/Along_for_the_Ride_(film)) | 3/7/26 |
| [The Half of It](https://en.wikipedia.org/wiki/The_Half_of_It) | 12/5/25 |
| [10 Things I Hate About You](https://en.wikipedia.org/wiki/10_Things_I_Hate_About_You) | 10/6/25 |
| [Flipped](https://en.wikipedia.org/wiki/Flipped_(2010_film)) | 2/7/26 |
| [Clueless](https://en.wikipedia.org/wiki/Clueless_(film)) | 11/15/25 |

## Completed TV shows

Source: distinct episode titles in `NetflixViewingHistory.csv`. The linked series pages supply creators, release years, seasons, and expected episode totals.

| Show and metadata source | Seasons | Distinct episodes / expected | Finale in export | Viewed finale |
| --- | ---: | ---: | --- | --- |
| [Gossip Girl](https://en.wikipedia.org/wiki/Gossip_Girl) | 6 | 121 / 121 | Gossip Girl: Season 6: New York, I Love You, XOXO | 11/5/26 |
| [Never Have I Ever](https://en.wikipedia.org/wiki/Never_Have_I_Ever_(TV_series)) | 4 | 40 / 40 | Never Have I Ever: Season 4: ...said goodbye | 11/6/26 |
| [Greenhouse Academy](https://en.wikipedia.org/wiki/Greenhouse_Academy) | 4 | 40 / 40 | Greenhouse Academy: Season 4: The Client | 3/7/25 |
| [Legacies](https://en.wikipedia.org/wiki/Legacies_(TV_series)) | 4 | 68 / 68 | Legacies: Season 4: Just Don't Be A Stranger, Okay? | 7/10/24 |
| [On My Block](https://en.wikipedia.org/wiki/On_My_Block_(TV_series)) | 4 | 38 / 38 | On My Block: Season 4: The Final Chapter | 9/2/26 |
| [Cobra Kai](https://en.wikipedia.org/wiki/Cobra_Kai) | 6 | 65 / 65 | Cobra Kai: Season 6: Ex-Degenerate | 2/15/25 |
| [No Good Nick](https://en.wikipedia.org/wiki/No_Good_Nick) | 1 | 20 / 20 | No Good Nick: Part 2: The Fool's Errand | 10/19/25 |
| [The Lying Game](https://en.wikipedia.org/wiki/The_Lying_Game) | 2 | 30 / 30 | The Lying Game: Season 2: To Lie For | 2/2/26 |
| [Teenage Bounty Hunters](https://en.wikipedia.org/wiki/Teenage_Bounty_Hunters) | 1 | 10 / 10 | Teenage Bounty Hunters: Something Sour Patch | 6/21/26 |
| [Queen Charlotte: A Bridgerton Story](https://en.wikipedia.org/wiki/Queen_Charlotte:_A_Bridgerton_Story) | 1 | 6 / 6 | Queen Charlotte: A Bridgerton Story: Crown Jewels | 5/29/26 |

## Planned books

Source: the Goodreads `to-read` shelf. All 15 entries start Not Started and unrated.

| Title | Book Id |
| --- | --- |
| The Midnight Library (The Midnight World, #1) | 52578297 |
| Ninth House (Ninth House Trilogy, #1) | 43263680 |
| Queen of Roses (Blood of a Fae, #1) | 63342028 |
| This Book Kills | 202204725 |
| The Weight of Blood | 59816818 |
| The Lying Game | 32895291 |
| Golden Son (Red Rising Saga, #2) | 18966819 |
| Heartless Hunter (The Crimson Moth, #1) | 127305713 |
| The Rose Bargain (The Rose Bargain, #1) | 211742041 |
| Defy the Night (Defy the Night, #1) | 50022883 |
| Shield of Sparrows (Shield of Sparrows, #1) | 217171544 |
| The Will of the Many (Hierarchy, #1) | 58416952 |
| Belladonna (Belladonna, #1) | 59227936 |
| They Wish They Were Us | 48717442 |
| Her Royal Highness (Royals, #2) | 41734205 |

## Recommended movies and shows

These are recommendations, not completed titles. The reasons are editorial inferences from the exports. All start Not Started and unrated.

| Title and metadata source | Type | Why it fits |
| --- | --- | --- |
| [The DUFF](https://en.wikipedia.org/wiki/The_Duff) | Movie | Teen friendships and romance, like The Kissing Booth and Never Have I Ever. |
| [Easy A](https://en.wikipedia.org/wiki/Easy_A) | Movie | School gossip and witty romance, like Clueless and 10 Things I Hate About You. |
| [Love, Rosie](https://en.wikipedia.org/wiki/Love,_Rosie_(film)) | Movie | Friends-to-lovers romance, like the To All the Boys films and Along for the Ride. |
| [The Hating Game](https://en.wikipedia.org/wiki/The_Hating_Game) | Movie | Workplace rivals-to-lovers, like Set It Up; you also marked the Sally Thorne book read. |
| [Anyone but You](https://en.wikipedia.org/wiki/Anyone_but_You) | Movie | Banter and pretend dating, like The Proposal and Set It Up. |
| [Pretty Little Liars](https://en.wikipedia.org/wiki/Pretty_Little_Liars) | TV show | Secrets, identity, and school drama, like The Lying Game and Gossip Girl. |
| [The O.C.](https://en.wikipedia.org/wiki/The_O.C.) | TV show | Relationship and class drama from a Gossip Girl co-creator. |
| [Dash & Lily](https://en.wikipedia.org/wiki/Dash_%26_Lily) | TV show | Bookish teen romance, like Never Have I Ever and the To All the Boys films. |
| [Maxton Hall: Season 1](https://www.ufa.de/en/productions/maxton-hall-die-welt-zwischen-uns) | TV show | Boarding-school rivalry and class tension, like Greenhouse Academy and Gossip Girl. This entry covers only season 1. |
| [My Lady Jane](https://en.wikipedia.org/wiki/My_Lady_Jane) | TV show | Historical romance plus fantasy, combining Queen Charlotte and Legacies. |

Maxton Hall season 1 episode count and release are also confirmed by [Amazon](https://www.aboutamazon.com/news/entertainment/maxton-hall-season-1-prime-video).
