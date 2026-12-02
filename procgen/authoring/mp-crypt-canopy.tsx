<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="mp-crypt-canopy" columns="0" tilewidth="179" tileheight="193" tilecount="3">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-mausoleum-mouth" />
      <property name="reserveImage" value="false" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-mausoleum-mouth.png" width="179" height="193" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="10" y="147" width="42" height="16" />
      <object id="2" name="contact" type="pillar" x="10" y="158" width="16" height="14">
        <ellipse />
      </object>
      <object id="3" name="contact" type="pillar" x="26" y="158" width="16" height="14">
        <ellipse />
      </object>
      <object id="4" name="contact" type="pillar" x="50" y="171" width="18" height="20">
        <ellipse />
      </object>
      <object id="5" name="contact" type="pillar" x="112" y="171" width="18" height="20">
        <ellipse />
      </object>
      <object id="6" name="contact" type="pillar" x="137" y="158" width="16" height="14">
        <ellipse />
      </object>
      <object id="7" name="contact" type="pillar" x="153" y="158" width="16" height="14">
        <ellipse />
      </object>
      <object id="8" name="contact" type="foundation" x="127" y="147" width="42" height="16" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-narthex-arch" />
      <property name="reserveImage" value="false" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-narthex-arch.png" width="80" height="108" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="1" y="91" width="16" height="16">
        <ellipse />
      </object>
      <object id="2" name="contact" type="pillar" x="63" y="91" width="16" height="16">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-violet-triptych" />
      <property name="reserveImage" value="false" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-violet-triptych.png" width="114" height="116" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="13" y="94" width="88" height="20" />
      <object id="2" name="contact" type="pillar" x="2" y="105" width="13" height="9">
        <ellipse />
      </object>
      <object id="3" name="contact" type="pillar" x="100" y="105" width="13" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
