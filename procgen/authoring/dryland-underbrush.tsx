<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="dryland-underbrush" columns="0" tilewidth="109" tileheight="81" tilecount="16">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-sulphur-cushion.png" width="56" height="42" />
  </tile>
  <tile id="1">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-yellow-bloom.png" width="41" height="29" />
  </tile>
  <tile id="2">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-sunburst-patch.png" width="52" height="31" />
  </tile>
  <tile id="3">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-yellow-bud.png" width="32" height="19" />
  </tile>
  <tile id="4">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-chalk-cushion.png" width="56" height="42" />
  </tile>
  <tile id="5">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-salt-bloom.png" width="41" height="29" />
  </tile>
  <tile id="6">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-white-alyssum.png" width="52" height="31" />
  </tile>
  <tile id="7">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-white-bud.png" width="32" height="19" />
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-gold-oasis-brake" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-gold-oasis-brake.png" width="109" height="81" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="51" y="42" width="12" height="10">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="69" y="40" width="12" height="10">
        <ellipse />
      </object>
      <object id="3" name="contact" type="tree" x="59" y="50" width="14" height="10">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="27" y="54" width="20" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-teal-oasis-brake" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-teal-oasis-brake.png" width="109" height="81" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="46" y="42" width="12" height="10">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="28" y="40" width="12" height="10">
        <ellipse />
      </object>
      <object id="3" name="contact" type="tree" x="36" y="50" width="14" height="10">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="62" y="54" width="20" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-tangle-root" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-tangle-root.png" width="73" height="51" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="28" y="24" width="17" height="11">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="45" y="10" width="16" height="9">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="22" y="36" width="15" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-blue-tangle-root" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-blue-tangle-root.png" width="73" height="51" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="28" y="24" width="17" height="11">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="45" y="10" width="16" height="9">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="22" y="36" width="15" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="12" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-leaning-bloomstock" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-leaning-bloomstock.png" width="69" height="50" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="19" y="27" width="27" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="13" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-teal-bloomstock" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-teal-bloomstock.png" width="69" height="50" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="23" y="27" width="27" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="14" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-flowering-palm-stool" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-flowering-palm-stool.png" width="64" height="58" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="32" y="35" width="14" height="11">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="15" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-blue-fern-stool" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-blue-fern-stool.png" width="64" height="46" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="22" y="26" width="18" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
