
var tempIndex = 0;
var tempData = [];
var orginalData = [];
var pageStatus = 0;
var paginationIndex = 0;
var serialNumber = 0;
var lastVisible = null;
var QuaryProduct = firebase.firestore().collection('Shops').orderBy('date', 'desc');

var arraykeywords = [];

function addKeyword() {
    const input = document.getElementById('search-keywords');
    const keyword = input.value.trim();

    if (keyword && !arraykeywords.includes(keyword)) {
        arraykeywords.push(keyword);
        renderKeywords();
        input.value = ''; // Clear the input field
        input.focus();
    }
}


// Listen for "Enter" key in the input field
$('#search-keywords').on('keydown', (e) => {
    console.log(e.currentTarget.value);
    if (e.key === 'Enter') {
        addKeyword();
    }
})



function removeKeyword(index) {
    if (index > -1) {
        arraykeywords.splice(index, 1); // Remove the keyword at the given index
        renderKeywords(); // Re-render the chips
    }
}

function renderKeywords() {
    const container = document.getElementById('keyword-chips');
    container.innerHTML = '';

    arraykeywords.forEach((keyword, index) => {
        const chip = document.createElement('div');
        chip.classList.add('keyword-chip');
        chip.innerHTML = `${keyword} <span onclick="removeKeyword(${index})" style="cursor:pointer; color:red; margin-left:8px;">&times;</span>`;
        container.appendChild(chip);
    });
}


function renderProductInfo() {

    serialNumber = 0;
    tempData = [];
    tempIndex = 0;
    orginalData = [];
    QuaryProduct = firebase.firestore().collection('Shops').orderBy('date', 'desc');

    QuaryProduct.limit(10).get().then((querySnapshot) => {
        $("#renderShopInforamtion").html('');
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        const fetchUserDetailsPromises = [];
        querySnapshot.forEach((doc) => {
            console.log(doc.data().userDocID);

            const userDetailPromise = firebase.firestore().collection('Userinfo').where("userID", '==', doc.data().userDocID).get().then((userDoc) => {
                if (!userDoc.empty) {
                    console.log(userDoc.docs[0].id)
                    const UserName = userDoc.docs[0].data().userName;
                    return { UserName: UserName, id: userDoc.docs[0].id };
                }
                return "Unknown User"; // Handle the case when no matching user is found
            });

            fetchUserDetailsPromises.push(userDetailPromise);

            userDetailPromise.then((USERNAME) => {
                tempData.push({
                    documentID: doc.id,
                    userInformation: USERNAME,
                    srNo: ++serialNumber,
                    ...doc.data()
                });

            });
        });
        return Promise.all(fetchUserDetailsPromises);
    }).then(() => {
        orginalData[pageStatus] = tempData;
        console.log(orginalData);
        renderShopInforamtion(orginalData, pageStatus);
    }).catch((error) => {
        console.error('Error fetching data:', error);
    });



} renderProductInfo();


function renderShopInforamtion(orginalData, pageStatus) {
    orginalData[pageStatus].forEach((data) => {
        console.log(data.userInformation)
        $("#renderShopInforamtion").append(`
            <tr id="${data.documentID}-parent" >
                <td>${data.srNo}</td>
                <td id="${data.documentID}-userName" style="cursor:pointer;" onclick="showShopInfo('${data.userInformation.id}')">${data.userInformation.UserName}</td>
                <td id="${data.documentID}-shopname">${data.shopName}</td>
                <td id="${data.documentID}-foundname">${data.founderName}</td>
                <td id="${data.documentID}-Cnumber">${data.contactNumber}</td>
                <td>
                    <button type="button" class="btn btn-sm shadow-none rounded-0 btn-info float-right mr-2" data-toggle="modal" data-target=".bd-shopup-modal-lg" id="${data.documentID}" onclick="EditShopInfo('${data.documentID}')" data-toggle='modal' data-target='#exampleModal'>
                        <i class="fas fa-pencil-alt"></i>
                    </button>
                </td>
                <td>
                    <button type="button" class="btn btn-sm shadow-none rounded-0 btn-danger float-right mr-2" id="${data.documentID}" onclick="DeleteShop('${data.documentID}')">
                        <i class="fas fa-trash-alt"></i>
                    </button>
                </td>
            </tr>
        `);
    })
}



var UplaodedImageURL = '';
var UplaodedLogoURL = '';
var UplaodedVideoURL = '';

function ClickToUplaodFilesUPD(value, NAME) {
    if (value === 'uploadImageLogoUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("uploadImageLogoUPD");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById('previewImgLOGOUPD').src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`${NAME}/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedLogoURL = url;
                        console.log(UplaodedLogoURL);
                        document.getElementById('previewImgLOGOUPD').src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a Logo file");
        }
    } else if (NAME === 'imagesinputFieldUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("imagesinputFieldUPD");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`IMAGES/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedImageURL = url;
                        console.log(UplaodedImageURL);
                        document.getElementById('ImagesPreviewsUPD').innerHTML = `<img src="${url}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;
                        document.getElementById(value).innerHTML = 'Uplaod';
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(value).innerHTML = 'Uplaod'
            swal("Please upload a Image file");
        }
    } else if (NAME === 'videosinputFieldUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("videosinputFieldUPD");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
            if (contentType.startsWith("video/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`VIDEOS/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedVideoURL = url;
                        document.getElementById('VideosPreviewsUPD').innerHTML = `<iframe src="${url}" style="width: 100%; height: 250px;" frameborder="0"></iframe>`;
                        console.log(UplaodedVideoURL)
                        document.getElementById(value).innerHTML = 'Uplaod'
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
                document.getElementById(value).innerHTML = 'Uplaod'
            }
        } else {
            swal("Please upload a Video file");
        }
    }

}

function showShopInfo(userDocID) {
    localStorage.setItem('userDocId', userDocID);
    console.log("UserdocID", localStorage.getItem('userDocId'));

    window.location.href = "./userProfile.html";
}

var UPDATESHOPDOCID = '';

function EditShopInfo(id) {
    UPDATESHOPDOCID = id;
    console.log(UPDATESHOPDOCID)
    var previewImgLOGO = document.getElementById('previewImgLOGOUPD');
    var shopName = document.getElementById('shopNameUPD');
    var shopFounder = document.getElementById('shopFounderUPD');
    var shopDescription = document.getElementById('shopDescriptionUPD');
    var shopLocation = document.getElementById('shopLocationUPD');
    var shopEmail = document.getElementById('shopEmailUPD');
    var shopContact = document.getElementById('shopContactUPD');
    var shopWhatsApp = document.getElementById('shopWhatsAppUPD');


    firebase.firestore().collection('Shops').doc(UPDATESHOPDOCID).get().then((doc) => {

        console.log(doc.data());
        UplaodedImageURL = doc.data().ImageURL || doc.data().shopLogo;
        UplaodedLogoURL = doc.data().shopLogo;
        arraykeywords = doc.data().keywordChips || [];
        renderKeywords(arraykeywords);
        // UplaodedVideoURL = doc.data().VideoURL;
        previewImgLOGO.src = doc.data().shopLogo;
        shopName.value = doc.data().shopName;
        shopFounder.value = doc.data().founderName;
        shopDescription.value = doc.data().description;
        shopLocation.value = doc.data().location;
        shopEmail.value = doc.data().email;
        shopContact.value = doc.data().contactNumber;
        shopWhatsApp.value = doc.data().whatsAppNumber;
        document.getElementById('ImagesPreviewsUPD').innerHTML = `<img src="${doc.data().ImageURL ? doc.data().ImageURL : doc.data().shopLogo}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;

    })


}


// function createKeywords(name) {
//     const lowercaseName = name.toLowerCase();

//     const nameArray = [];

//     for (let i = 0; i < lowercaseName.length; i++) {
//         let substring = '';
//         for (let j = 0; j <= i; j++) {
//             substring += lowercaseName[j];
//         }
//         nameArray.push(substring);
//     }
//     return nameArray;
// }

function createKeywords(wordsArray) {
    if (!Array.isArray(wordsArray)) return [];

    const keywordsSet = new Set(); // Using a Set to avoid duplicate keywords

    wordsArray.forEach(word => {
        const lowercaseWord = word.toLowerCase();

        for (let i = 0; i < lowercaseWord.length; i++) {
            keywordsSet.add(lowercaseWord.substring(0, i + 1));
        }
    });

    return Array.from(keywordsSet); // Convert Set back to Array
}



function ClickTOUpdateShop(id) {
    console.log(id);
    console.log(UPDATESHOPDOCID);

    let previewImgLOGO = document.getElementById('previewImgLOGOUPD');
    let shopName = document.getElementById('shopNameUPD');
    let shopFounder = document.getElementById('shopFounderUPD');
    let shopDescription = document.getElementById('shopDescriptionUPD');
    let shopLocation = document.getElementById('shopLocationUPD');
    let shopEmail = document.getElementById('shopEmailUPD');
    let shopContact = document.getElementById('shopContactUPD');
    let shopWhatsApp = document.getElementById('shopWhatsAppUPD');

    let errorFields = {
        'error-name-u': shopName.value.trim() === '',
        'error-founder-u': shopFounder.value.trim() === '',
        'error-descr-u': shopDescription.value.trim() === '',
        'error-location-u': shopLocation.value.trim() === '',
        'error-email-u': shopEmail.value.trim() === '',
        'error-number-u': shopContact.value.trim() === '' || shopContact.value === '+91',
        'error-whatsapp-u': shopWhatsApp.value.trim() === '',
        'error-keywords': !arraykeywords || arraykeywords.length === 0,
        'error-logo-u': previewImgLOGO.src.includes('flaticon.com/512/126/126477.png') || previewImgLOGO.src.trim() === ''
    };

    let hasError = false;

    Object.keys(errorFields).forEach((errorId) => {
        let errorElement = document.getElementById(errorId);
        if (errorFields[errorId]) {
            errorElement.classList.add('text-danger');
            hasError = true;
        } else {
            errorElement.classList.remove('text-danger');
        }
    });

    if (hasError) {
        document.getElementById(id).innerHTML = 'Update';
        return;
    }

    // Show loading spinner on button
    document.getElementById(id).innerHTML = '<i class="fa-solid fa-spinner fa-spin fa-lg text-white"></i>';

    // // Process Keywords
    // let KewordsChips = arraykeywords.map(createKeywords);
    // let SHOPSNAME = createKeywords(shopName.value);
    // let SHOPCONTACT = createKeywords(shopContact.value);
    // let SHOPFOUNDER = createKeywords(shopFounder.value);
    // [ shopName.value, shopContact.value, shopFounder.value, ...arraykeywords ]
    let KEYWORDS = createKeywords([shopName.value, shopContact.value, shopFounder.value, ...arraykeywords]);

    console.log(KEYWORDS);

    // Update Firestore
    firebase.firestore().collection('Shops').doc(UPDATESHOPDOCID).update({
        shopLogo: previewImgLOGO.src,
        shopName: shopName.value.trim(),
        founderName: shopFounder.value.trim(),
        description: shopDescription.value.trim(),
        location: shopLocation.value.trim(),
        keywords: KEYWORDS,
        keywordChips: arraykeywords,
        email: shopEmail.value.trim(),
        contactNumber: shopContact.value.trim(),
        whatsAppNumber: shopWhatsApp.value.trim(),
        ImageURL: UplaodedImageURL
    }).then(() => {
        swal("Successfully!", "Data Successfully Updated!", "success").then(() => {
            resetShopForm();
            document.getElementById(id).innerHTML = 'Update';
            $(".bd-shopup-modal-lg").modal('hide');
            document.querySelectorAll('.modal-backdrop').forEach((element) => element.remove());
        });
    }).catch((error) => {
        console.error("Error updating document: ", error);
        document.getElementById(id).innerHTML = 'Update';
        swal("Error!", "Something went wrong. Please try again.", "error");
    });
}

// Function to reset form after successful update
function resetShopForm() {
    document.getElementById('previewImgLOGOUPD').src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
    document.getElementById('shopNameUPD').value = '';
    document.getElementById('shopFounderUPD').value = '';
    document.getElementById('shopDescriptionUPD').value = '';
    document.getElementById('shopLocationUPD').value = '';
    document.getElementById('shopEmailUPD').value = '';
    document.getElementById('shopContactUPD').value = '';
    document.getElementById('shopWhatsAppUPD').value = '';
    document.getElementById('ImagesPreviewsUPD').innerHTML = '';
    document.getElementById("imagesinputFieldUPD").value = '';
    UplaodedImageURL = '';
}


function ResetUserSearch(params) {
    var USERLISTCHILD = document.getElementById("renderShopInforamtion");
    if (document.getElementById('MySearch').value == "") {
        while (USERLISTCHILD.childElementCount !== 0) {
            USERLISTCHILD.firstChild.remove();
        }
        renderProductInfo();
    }

}

function searchUserInfo() {
    var MySearch = document.getElementById('MySearch').value;
    const INPUTVALUE = MySearch.toLowerCase();  // Corrected method name
    console.log(INPUTVALUE);
    tempData = [];
    serialNumber = 0;

    QuaryProduct = firebase.firestore().collection('Shops').orderBy('date', 'desc');
    QuaryProduct = QuaryProduct.where("keywords", "array-contains", INPUTVALUE);
    QuaryProduct.limit(10).get().then((querySnapshot) => {
        $("#renderShopInforamtion").html('');
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];

        const fetchUserDetailsPromises = [];
        querySnapshot.forEach((doc) => {
            console.log(doc.data().userDocID);

            const userDetailPromise = firebase.firestore().collection('Userinfo').where("userID", '==', doc.data().userDocID).get().then((userDoc) => {
                if (!userDoc.empty) {
                    console.log(userDoc.docs[0].id)
                    const UserName = userDoc.docs[0].data().userName;
                    return { UserName: UserName, id: userDoc.docs[0].id };
                }
                return "Unknown User"; // Handle the case when no matching user is found
            });

            fetchUserDetailsPromises.push(userDetailPromise);

            userDetailPromise.then((USERNAME) => {
                tempData.push({
                    documentID: doc.id,
                    userInformation: USERNAME,
                    srNo: ++serialNumber,
                    ...doc.data()
                });

            });
        });
        return Promise.all(fetchUserDetailsPromises);
    }).then(() => {
        orginalData[pageStatus] = tempData;
        console.log(orginalData);
        renderShopInforamtion(orginalData, pageStatus);
    })

}


function DeleteShop(id) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("Shops").doc(id).delete().then(function () {

            document.getElementById(`${id}-parent`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}

var PrevBt = document.getElementById('PrevBt');
var NextBt = document.getElementById('NextBt');

function nextPage() {
    tempData = [];
    tempIndex = 0;
    if (pageStatus === paginationIndex) {
        paginationIndex++;
        pageStatus++;
        QuaryProduct.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available");
                    return;
                }
                else {
                    $("#renderShopInforamtion").html('');
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    const fetchUserDetailsPromises = [];
                    querySnapshot.forEach((doc) => {
                        console.log(doc.data().userDocID);

                        const userDetailPromise = firebase.firestore().collection('Userinfo').where("userID", '==', doc.data().userDocID).get().then((userDoc) => {
                            if (!userDoc.empty) {
                                console.log(userDoc.docs[0].id)
                                const UserName = userDoc.docs[0].data().userName;
                                return { UserName: UserName, id: userDoc.docs[0].id };
                            }
                            return "Unknown User"; // Handle the case when no matching user is found
                        });

                        fetchUserDetailsPromises.push(userDetailPromise);

                        userDetailPromise.then((USERNAME) => {
                            tempData.push({
                                documentID: doc.id,
                                userInformation: USERNAME,
                                srNo: ++serialNumber,
                                ...doc.data()
                            });

                        });
                    });
                    return Promise.all(fetchUserDetailsPromises);
                }
            }).then(() => {
                orginalData[pageStatus] = tempData;
                console.log(orginalData);
                renderShopInforamtion(orginalData, pageStatus);
            })
    }
    else {
        if (orginalData.length - 1 !== pageStatus) {
            $("#renderShopInforamtion").html('');
            renderShopInforamtion(orginalData, pageStatus + 1);
            pageStatus++;
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(orginalData)
        console.log(`pageStatus : ${pageStatus} , paginationIndex : ${paginationIndex}`)
    }
    PrevBt.disabled = false;

}

function previousPage() {
    NextBt.disabled = false;
    if (pageStatus > 0) {
        $("#renderShopInforamtion").html('');
        pageStatus--;
        renderShopInforamtion(orginalData, pageStatus);
        if (orginalData.length === 1 && pageStatus === 0) {

            NextBt.disabled = true;
        } else {

            NextBt.disabled = false;
        }
    }
    if (pageStatus === 0) {
        PrevBt.disabled = true;
    }
}