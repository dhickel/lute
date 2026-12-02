<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fable-village-wares" columns="0" tilewidth="71" tileheight="70" tilecount="34">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-lidded-packing-case" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-lidded-packing-case.png" width="32" height="30" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="16" width="13" height="8" />
      <object id="2" name="contact" type="foundation" x="16" y="13" width="12" height="9" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-open-packing-case" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-open-packing-case.png" width="31" height="28" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="14" width="14" height="8" />
      <object id="2" name="contact" type="foundation" x="16" y="12" width="12" height="9" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-nested-cases" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-nested-cases.png" width="64" height="29" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="13" width="24" height="9" />
      <object id="2" name="contact" type="foundation" x="36" y="13" width="25" height="9" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-freight-crates" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-freight-crates.png" width="62" height="62" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="33" width="18" height="11" />
      <object id="2" name="contact" type="foundation" x="21" y="36" width="14" height="10" />
      <object id="3" name="contact" type="foundation" x="35" y="46" width="17" height="13" />
      <object id="4" name="contact" type="foundation" x="53" y="35" width="7" height="9" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-tower-of-crates" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-tower-of-crates.png" width="25" height="70" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="53" width="21" height="14" />
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-bale-stack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-bale-stack.png" width="53" height="47" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="18" width="16" height="12" />
      <object id="2" name="contact" type="foundation" x="17" y="30" width="20" height="13" />
      <object id="3" name="contact" type="foundation" x="34" y="17" width="15" height="14" />
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-stacked-fodder" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-stacked-fodder.png" width="49" height="61" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="27" width="16" height="16" />
      <object id="2" name="contact" type="foundation" x="17" y="41" width="23" height="15" />
      <object id="3" name="contact" type="foundation" x="35" y="19" width="11" height="14" />
    </objectgroup>
  </tile>
  <tile id="7" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-bound-bale" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-bound-bale.png" width="28" height="32" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="14" width="11" height="10" />
      <object id="2" name="contact" type="foundation" x="14" y="17" width="11" height="11" />
    </objectgroup>
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-barrel-crate-lot" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-barrel-crate-lot.png" width="48" height="49" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="25" width="18" height="10" />
      <object id="2" name="contact" type="foundation" x="9" y="37" width="12" height="10" />
      <object id="3" name="contact" type="foundation" x="28" y="29" width="17" height="13" />
      <object id="4" name="contact" type="round" x="21" y="18" width="11" height="11">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-coopers-stock" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-coopers-stock.png" width="47" height="52" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="36" width="16" height="11">
        <ellipse />
      </object>
      <object id="2" name="contact" type="foundation" x="18" y="39" width="11" height="10" />
      <object id="3" name="contact" type="foundation" x="29" y="29" width="16" height="13" />
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-tied-parcels" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-tied-parcels.png" width="56" height="42" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="26" width="13" height="10">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="15" y="23" width="13" height="12">
        <ellipse />
      </object>
      <object id="3" name="contact" type="foundation" x="29" y="26" width="24" height="12" />
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-sack-bale-lot" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-sack-bale-lot.png" width="57" height="43" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="14" width="13" height="12">
        <ellipse />
      </object>
      <object id="2" name="contact" type="foundation" x="14" y="20" width="13" height="10" />
      <object id="3" name="contact" type="foundation" x="25" y="27" width="24" height="13" />
      <object id="4" name="contact" type="foundation" x="44" y="17" width="10" height="12" />
    </objectgroup>
  </tile>
  <tile id="12" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-dispatch-pile" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-dispatch-pile.png" width="71" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="11" y="35" width="18" height="12" />
      <object id="2" name="contact" type="round" x="3" y="41" width="11" height="13">
        <ellipse />
      </object>
      <object id="3" name="contact" type="foundation" x="20" y="46" width="20" height="12" />
      <object id="4" name="contact" type="foundation" x="42" y="49" width="22" height="11" />
      <object id="5" name="contact" type="foundation" x="64" y="33" width="5" height="12" />
    </objectgroup>
  </tile>
  <tile id="13" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-shallow-parts-box" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-shallow-parts-box.png" width="32" height="25" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="8" width="12" height="8" />
      <object id="2" name="contact" type="foundation" x="13" y="13" width="16" height="8" />
    </objectgroup>
  </tile>
  <tile id="14" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-cellar-casks" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-cellar-casks.png" width="43" height="41" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="26" width="16" height="12">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="23" y="26" width="16" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="15" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-honey-kegs" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-honey-kegs.png" width="39" height="34" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="21" width="15" height="10">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="21" y="21" width="15" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="16" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-hooped-cask" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-hooped-cask.png" width="33" height="46" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="6" width="25" height="35">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="17" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-recumbent-cask" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-recumbent-cask.png" width="33" height="23" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="6" width="25" height="13">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="18" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-harvest-hamper" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-harvest-hamper.png" width="22" height="28" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="16" width="14" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="19" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-produce-basket" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-produce-basket.png" width="23" height="21" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="11" width="17" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="20" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-shallow-basket" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-shallow-basket.png" width="20" height="18" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="9" width="15" height="7">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="21" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-wash-tub" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-wash-tub.png" width="24" height="24" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="13" width="18" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="22" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-oval-wash-tub" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-oval-wash-tub.png" width="32" height="27" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="15" width="26" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="23" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-drawstring-sack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-drawstring-sack.png" width="17" height="22" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="12" width="13" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="24" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-flour-sack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-flour-sack.png" width="24" height="17" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="7" width="20" height="8" />
    </objectgroup>
  </tile>
  <tile id="25" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-tall-feed-sack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-tall-feed-sack.png" width="24" height="30" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="19" width="18" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="26" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-iron-bucket" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-iron-bucket.png" width="14" height="21" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="13" width="10" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="27" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-crockery-hutch" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-crockery-hutch.png" width="50" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="46" width="46" height="11" />
    </objectgroup>
  </tile>
  <tile id="28" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-potters-cupboard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-potters-cupboard.png" width="50" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="46" width="46" height="11" />
    </objectgroup>
  </tile>
  <tile id="29" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-book-pedlars-hutch" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-book-pedlars-hutch.png" width="50" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="46" width="46" height="11" />
    </objectgroup>
  </tile>
  <tile id="30" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-clothiers-hutch" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-clothiers-hutch.png" width="50" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="46" width="46" height="11" />
    </objectgroup>
  </tile>
  <tile id="31" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-herbalists-hutch" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-herbalists-hutch.png" width="50" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="46" width="46" height="11" />
    </objectgroup>
  </tile>
  <tile id="32" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-scribes-counter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-scribes-counter.png" width="50" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="53" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="45" y="53" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="33" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-potters-counter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-potters-counter.png" width="50" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="53" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="45" y="53" width="3" height="8" />
    </objectgroup>
  </tile>
</tileset>
